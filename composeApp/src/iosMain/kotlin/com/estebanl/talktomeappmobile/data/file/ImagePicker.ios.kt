package com.estebanl.talktomeappmobile.data.file

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.refTo
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSData
import platform.Photos.*
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.darwin.NSObject
import platform.posix.memcpy
import kotlin.coroutines.resume

private suspend fun requestPhotoLibraryPermission(): Boolean = suspendCancellableCoroutine { cont ->
    val status = PHPhotoLibrary.authorizationStatus()
    if (status == PHAuthorizationStatusAuthorized) {
        cont.resume(true)
    } else if (status == PHAuthorizationStatusNotDetermined) {
        PHPhotoLibrary.requestAuthorization { newStatus ->
            cont.resume(newStatus == PHAuthorizationStatusAuthorized)
        }
    } else {
        cont.resume(false)
    }
}

actual class ImagePicker {
    actual suspend fun pickImage(): FileData? {
        val isAuthorized = requestPhotoLibraryPermission()
        if (!isAuthorized) return null

        return suspendCancellableCoroutine { continuation ->
            val rootViewController = getRootViewController()
            if (rootViewController == null) {
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }

            val imagePickerController = UIImagePickerController()
            imagePickerController.sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary

            val delegate = object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
                override fun imagePickerController(picker: UIImagePickerController, didFinishPickingMediaWithInfo: Map<Any?, *>) {
                    picker.dismissViewControllerAnimated(true, null)
                    val image = didFinishPickingMediaWithInfo["UIImagePickerControllerOriginalImage"] as? UIImage
                    if (image != null) {
                        val data = UIImageJPEGRepresentation(image, 0.8) ?: return
                        val byteArray = data.toByteArray()
                        val fileData = FileData(
                            fileName = "image.jpg",
                            mimeType = "image/jpeg",
                            data = byteArray
                        )
                        continuation.resume(fileData)
                    } else {
                        continuation.resume(null)
                    }
                }

                override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                    picker.dismissViewControllerAnimated(true, null)
                    continuation.resume(null)
                }
            }

            imagePickerController.delegate = delegate
            rootViewController.presentViewController(imagePickerController, animated = true, completion = null)

            continuation.invokeOnCancellation {
                imagePickerController.dismissViewControllerAnimated(true, null)
            }
        }
    }
}

private fun getRootViewController(): UIViewController? {
    val window = UIApplication.sharedApplication.keyWindow ?: UIApplication.sharedApplication.windows.firstOrNull() as? platform.UIKit.UIWindow
    return window?.rootViewController
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val byteArray = ByteArray(this.length.toInt())
    memcpy(byteArray.refTo(0), this.bytes, this.length)
    return byteArray
}
