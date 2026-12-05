package ru.omgtu.babikova.spacelaunches.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import org.jetbrains.compose.resources.ExperimentalResourceApi
import ru.omgtu.babikova.spacelaunches.domain.Launch
import ru.omgtu.babikova.spacelaunches.domain.LaunchPage
import ru.omgtu.babikova.spacelaunches.domain.LaunchRepository
import ru.omgtu.babikova.spacelaunches.resources.Res

private const val PAGE_SIZE = 20

internal class LaunchRepositoryImpl(
    private val client: HttpClient,
    private val cache: LaunchCache,
) : LaunchRepository {

    override suspend fun getLaunches(query: String, offset: Int): LaunchPage {
        val page = try {
            requestPage(query, offset)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            cachedPage(query) ?: throw exception
        }
        if (!page.fromCache) cache.upsert(page.items)
        return page
    }

    override suspend fun getCachedLaunches(): List<Launch> = cache.read()

    override suspend fun getLaunch(id: String): Launch? {
        val launch = try {
            getRecord("launch/$id/", "launch", LaunchDto.serializer(), LaunchDto::toDomain)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            return cache.find(id) ?: throw exception
        }
        if (launch != null) cache.upsert(listOf(launch))
        return launch ?: cache.find(id)
    }

    override suspend fun getAgency(id: Int) =
        getRecord("agencies/$id/", "agency", AgencyDto.serializer(), AgencyDto::toDomain)

    override suspend fun getPad(id: Int) =
        getRecord("pad/$id/", "pad", PadDto.serializer(), PadDto::toDomain)

    private suspend fun requestPage(query: String, offset: Int): LaunchPage {
        val body = client.get(apiUrl("launch/")) {
            parameter("limit", PAGE_SIZE)
            parameter("offset", offset)
            if (query.isNotBlank()) parameter("search", query.trim())
        }.bodyAsText()

        val page = decodeLaunchPage(body)
        return withContext(Dispatchers.Default) {
            val nextOffset = if (page.next != null && page.results.isNotEmpty()) {
                offset + page.results.size
            } else {
                null
            }
            LaunchPage(page.results.map(LaunchDto::toDomain), nextOffset)
        }
    }

    private fun cachedPage(query: String): LaunchPage? {
        val matches = cache.read().filter {
            query.isBlank() || it.name.contains(query.trim(), ignoreCase = true)
        }
        return if (matches.isEmpty()) null else LaunchPage(matches, nextOffset = null, fromCache = true)
    }

    private suspend fun <T, R> getRecord(
        path: String,
        operation: String,
        serializer: KSerializer<T>,
        map: (T) -> R,
    ): R? {
        val body = try {
            client.get(apiUrl(path)).bodyAsText()
        } catch (exception: ClientRequestException) {
            if (exception.response.status == HttpStatusCode.NotFound) return null
            throw exception
        }

        return map(decodeRecord(operation, serializer, body))
    }

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun apiUrl(path: String): String {
        val baseUrl = Res.readBytes("files/launch-api-url.txt").decodeToString().trim().trimEnd('/')
        check(baseUrl.startsWith("https://"))
        return "$baseUrl/$path"
    }
}
