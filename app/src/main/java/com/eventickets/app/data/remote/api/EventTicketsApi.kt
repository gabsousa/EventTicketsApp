package com.eventickets.app.data.remote.api

import com.eventickets.app.data.remote.dto.ChargeRequestDto
import com.eventickets.app.data.remote.dto.ChargeResponseDto
import com.eventickets.app.data.remote.dto.CityDto
import com.eventickets.app.data.remote.dto.EventDetailsDto
import com.eventickets.app.data.remote.dto.EventDto
import com.eventickets.app.data.remote.dto.TicketDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato HTTP. Uma única interface Retrofit para todo o backend do app.
 * Detalhes de serialização ficam nos DTOs; a assinatura fala em DTOs, nunca em domínio.
 */
interface EventTicketsApi {

    @GET("v1/events/featured")
    suspend fun getFeaturedEvents(@Query("city_id") cityId: String?): List<EventDto>

    @GET("v1/events")
    suspend fun getEventsByCity(@Query("city_id") cityId: String): List<EventDto>

    @GET("v1/events/search")
    suspend fun searchEvents(
        @Query("q") query: String,
        @Query("city_id") cityId: String?,
    ): List<EventDto>

    @GET("v1/events/{id}")
    suspend fun getEventDetails(@Path("id") eventId: String): EventDetailsDto

    @GET("v1/cities")
    suspend fun getCities(): List<CityDto>

    @POST("v1/charges")
    suspend fun charge(@Body body: ChargeRequestDto): ChargeResponseDto

    @GET("v1/tickets")
    suspend fun getTickets(): List<TicketDto>
}
