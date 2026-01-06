@file:OptIn(kotlinx.cinterop.BetaInteropApi::class)

package com.estebanl.talktomeappmobile.data.file

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.refTo
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.*
import platform.PhotosUI.*
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIViewController
import platform.darwin.NSObject
import platform.posix.memcpy
import kotlin.coroutines.resume

actual class ImagePicker {
    private var pickerDelegate: PHPickerViewControllerDelegateProtocol? = null

    actual suspend fun pickImage(): FileData? {
        return suspendCancellableCoroutine { continuation ->
            val rootViewController = getRootViewController()
            if (rootViewController == null) {
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }

            val configuration = PHPickerConfiguration()
            configuration.selectionLimit = 1
            configuration.filter = PHPickerFilter.imagesFilter

            val picker = PHPickerViewController(configuration)

            val delegate = object : NSObject(), PHPickerViewControllerDelegateProtocol {
                override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
                    picker.dismissViewControllerAnimated(true, null)

                    @Suppress("UNCHECKED_CAST")
                    val results = didFinishPicking as? List<PHPickerResult>
                    val result = results?.firstOrNull()

                    if (result != null) {
                        val itemProvider = result.itemProvider
                        if (itemProvider.hasItemConformingToTypeIdentifier("public.image")) {
                            itemProvider.loadFileRepresentationForTypeIdentifier("public.image") { url, error ->
                                if (error != null || url == null) {
                                    continuation.resume(null)
                                    return@loadFileRepresentationForTypeIdentifier
                                }

                                val imageData = NSData.create(contentsOfFile = url.path ?: "")
                                val image = if (imageData != null) UIImage.imageWithData(imageData) else null

                                if (image != null) {
                                    val data = UIImageJPEGRepresentation(image, 0.8)
                                    if (data != null) {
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
                                } else {
                                    continuation.resume(null)
                                }
                            }
                        } else {
                            continuation.resume(null)
                        }
                    } else {
                        continuation.resume(null)
                    }
                }
            }

            pickerDelegate = delegate
            picker.delegate = delegate
            rootViewController.presentViewController(picker, animated = true, completion = null)

            continuation.invokeOnCancellation {
                picker.dismissViewControllerAnimated(true, null)
                pickerDelegate = null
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
