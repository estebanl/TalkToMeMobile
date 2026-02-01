package com.estebanl.talktomeappmobile.data.network

object ApiConstants {
    const val BASE_URL = "https://bluetoothchat.azurewebsites.net"

    object Endpoints {
        const val USER = "/api/user"
        const val USER_BY_HASH_IDS = "/api/UsersByHashes"
        const val USER_REGISTER = "/api/user/register"
        const val USER_LOGIN = "/api/user/login"
        const val USER_REFRESH_TOKEN = "/api/user/refresh-token"
        const val USER_VERIFY_EMAIL = "/api/user/verify-email-code"
        const val USER_FORGOT_PASSWORD = "/api/auth/reset-password"


        const val USER_PROFILE_PHOTO = "/api/User/ProfilePhoto"
        const val USER_PHOTO = "/api/UserPhoto"
        const val USER_FCM_TOKEN = "/api/User/FCMToken"
        const val PROFILE_UPDATE_WHO_CAN_TALK = "/api/profile/UpdateWhoCanTalkProfile"


        // Chat endpoints
        const val CHAT_SEND_MESSAGE = "/api/Chat/Message"
        const val CHAT_LIST = "/api/Chat"
        const val CHAT_GET_BY_ID = "/api/Chat/{chatId}"
        const val CHAT_MESSAGES = "/api/Chat/{chatId}/Messages"

        const val GENDER_GET_ALL = "/api/gender/"
    }
}

