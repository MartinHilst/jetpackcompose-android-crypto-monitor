package br.com.fiap.martinhilst.pontogs.service

import br.com.fiap.martinhilst.pontogs.model.TickerResponse
import retrofit2.Response
import retrofit2.http.GET

interface MercadoBitcoinService {

    @GET("api/BTC/ticker/")
    suspend fun getTicker(): Response<TickerResponse>
}