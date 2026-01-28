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
        const val USER_RESET_PASSWORD = "/api/user/reset-password"
        const val USER_TALKED_LOCATIONS = "/api/user/GetTalkedLocations"
        const val USER_RANKING_BY_FILTER = "/api/user/GetRankingByFilter"
        const val USER_RANKING_ALL = "/api/user/GetRankingByUserNameAll"
        const val USER_FOUND_BLUETOOTH = "/api/user/getUsersFoundByBluetooth"

        const val USER_PROFILE_PHOTO = "/api/User/ProfilePhoto"
        const val USER_PHOTO = "/api/UserPhoto"
        const val USER_FCM_TOKEN = "/api/User/FCMToken"

        const val PROFILE_GET_BY_USERNAME = "/api/profile/getProfileByUsername"
        const val PROFILE_GET_BY_USERNAMES = "/api/profile/getProfilesByUserNames"
        const val PROFILE_ADD_PHOTO = "/api/profile/addPhotoToProfile"
        const val PROFILE_UPDATE_PHOTO = "/api/profile/addOrUpdatePhotoProfile"
        const val PROFILE_UPDATE_PHOTO_DAY = "/api/profile/addOrUpdatePhotoOfTheDay"
        const val PROFILE_UPDATE_WHO_CAN_TALK = "/api/profile/UpdateWhoCanTalkProfile"

        const val BEACON_GET_NEARBY_USERS = "/api/beacon/getNearbyUsers"
        const val BEACON_LOG_PROXIMITY_EVENT = "/api/beacon/logProximityEvent"

        const val FIREBASE_SEND_MESSAGE = "/api/firebase/sendMessage"
        const val FIREBASE_CONNECT = "/api/firebase/connect"
        const val FIREBASE_DISCONNECT = "/api/firebase/disconnect"
        const val FIREBASE_UPDATE_TOKEN = "/api/firebase"
        const val FIREBASE_DELETE_MESSAGE = "/api/firebase/delete-message"

        // Chat endpoints
        const val CHAT_SEND_MESSAGE = "/api/Chat/Message"
        const val CHAT_LIST = "/api/Chat"
        const val CHAT_GET_BY_ID = "/api/Chat/{chatId}"
        const val CHAT_MESSAGES = "/api/Chat/{chatId}/Messages"

        const val GENDER_GET_ALL = "/api/gender/"

        const val WALKING_VIEW_GET = "/api/walkingView"
        const val WALKING_VIEW_CREATE = "/api/walkingView/createWalkingView"
    }
}

