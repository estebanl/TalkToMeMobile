package com.estebanl.talktomeappmobile.data.network.api

import com.estebanl.talktomeappmobile.data.network.ApiConstants
import com.estebanl.talktomeappmobile.data.network.models.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.http.*

class ProfileApiService(private val client: HttpClient) {

    suspend fun getUser(): CustomResponse<ProfileResponse> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER}").body()
    }

    suspend fun getProfileByUsername(username: String): CustomResponse<ProfileResponse> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PROFILE_GET_BY_USERNAME}/$username").body()
    }

    suspend fun getProfilesByUserNames(model: GetProfilesByUserNamesModel): CustomResponse<List<ProfileResponse>> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PROFILE_GET_BY_USERNAMES}") {
            contentType(ContentType.Application.Json)
            setBody(model)
        }.body()
    }

    suspend fun getProfilesByHashIds(model: GetProfilesByHashIdsModel): CustomResponse<List<ProfileResponse>> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_BY_HASH_IDS}") {
            contentType(ContentType.Application.Json)
            setBody(model)
        }.body()
    }

    suspend fun updateWhoCanTalk(model: UpdateWhoCanTalkProfileModel): CustomResponse<Any> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.PROFILE_UPDATE_WHO_CAN_TALK}") {
            contentType(ContentType.Application.Json)
            setBody(model)
        }.body()
    }

    suspend fun updateFcmToken(model: UpdateFcmTokenRequestModel): CustomResponse<ProfileResponse> {
        return client.put("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_FCM_TOKEN}") {
            contentType(ContentType.Application.Json)
            setBody(model)
        }.body()
    }

    suspend fun addPhotoToProfile(
        userName: String,
        userEmail: String,
        photoData: ByteArray,
        photoFileName: String,
        photoMimeType: String,
        description: String? = null
    ): CustomResponse<ProfilePhotoResponse> {

        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_PROFILE_PHOTO}") {
            setBody(MultiPartFormDataContent(
                formData {
                    append("photo", photoData, Headers.build {
                        append(HttpHeaders.ContentType, photoMimeType)
                        append(HttpHeaders.ContentDisposition, "filename=\"${photoFileName}\"")
                    })
                }
            ))
        }.body()
    }

    suspend fun uploadUserPhoto(
        photoData: ByteArray,
        photoFileName: String,
        photoMimeType: String,
        description: String? = null
    ): CustomResponse<UserPhotoResponse> {
        return client.post("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_PHOTO}") {
            setBody(MultiPartFormDataContent(
                formData {
                    append("photo", photoData, Headers.build {
                        append(HttpHeaders.ContentType, photoMimeType)
                        append(HttpHeaders.ContentDisposition, "filename=\"${photoFileName}\"")
                    })
                    description?.let {
                        append("description", it)
                    }
                }
            ))
        }.body()
    }

    suspend fun getUserPhotos(
        page: Int = 1,
        pageSize: Int = 10
    ): CustomResponse<UserPhotosListResponse> {
        return client.get("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_PHOTO}") {
            parameter("page", page)
            parameter("pageSize", pageSize)
        }.body()
    }

    suspend fun deleteUserPhoto(photoId: String): CustomResponse<Unit> {
        return client.delete("${ApiConstants.BASE_URL}${ApiConstants.Endpoints.USER_PHOTO}/$photoId").body()
    }
}

