package com.harak.honzikovamoudra.Common

import com.harak.honzikovamoudra.Service.RetrofitClient
import com.harak.honzikovamoudra.Service.RetrofitService

object Common {

    val WEB_URL = "https://starozitnostiharak.wz.cz/"
    private val BASE_URL = "https://starozitnostiharak.wz.cz/AppData/honzikova_moudra/"
    public val ADMIN_PASSWORD = "Honz@rulez24"
    public val ADMIN_LOGIN = "LikeHunter"
    public val FACEBOOK_GROUP = "https://www.facebook.com/groups/472719120086446"
    public val LINKED_IN_ACCOUNT = "https://www.linkedin.com/in/jan-har%C3%A1k-2a9367106/"
    public val API_KEY = "f9f61f79-fd00-4b49-a40a-ffb6c2904fb4"
    public var IMAGE_SRC = "https://starozitnostiharak.wz.cz/AppData/honzikova_moudra/images/"

    val retrofitService: RetrofitService
        get()= RetrofitClient.getClient(BASE_URL).create(RetrofitService::class.java)
}