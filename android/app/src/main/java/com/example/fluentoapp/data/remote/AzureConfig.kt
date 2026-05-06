package com.example.fluentoapp.data.remote
import com.example.fluentoapp.BuildConfig
// Azure credentials — yahan apni values daalo
// Production mein: BuildConfig ya encrypted storage use karo
object AzureConfig {
    const val SPEECH_KEY =BuildConfig.AZURE_API_KEY
    // Azure portal se copy ki thi
    const val SPEECH_REGION = "centralindia"               // jo region choose kiya tha
}