package com.cyberweekcompanion.app.data.model

import com.cyberweekcompanion.app.data.local.ConnectionEntity
import com.cyberweekcompanion.app.data.local.NetworkingProfileEntity
import com.google.gson.Gson
import com.google.gson.JsonParser
import java.security.MessageDigest
import java.util.Locale

data class NetworkingProfile(
    val fullName: String,
    val professionalTitle: String = "",
    val organisation: String = "",
    val interests: String = "",
    val introduction: String = "",
    val email: String = "",
    val website: String = "",
    val publicFields: Set<String> = setOf("fullName")
)

data class SharedNetworkingProfile(
    val fullName: String,
    val professionalTitle: String = "",
    val organisation: String = "",
    val interests: String = "",
    val introduction: String = "",
    val email: String = "",
    val website: String = ""
) {
    val stableId: String get() = MessageDigest.getInstance("SHA-256")
        .digest("${fullName.trim().lowercase(Locale.ROOT)}|${organisation.trim().lowercase(Locale.ROOT)}|${email.trim().lowercase(Locale.ROOT)}".toByteArray())
        .take(16).joinToString("") { "%02x".format(it) }
}

object NetworkingQrPayload {
    const val VERSION = 1
    private const val TYPE = "cyberweek-networking"
    private const val MAX_PAYLOAD_BYTES = 2700
    private val allowed = setOf("fullName", "professionalTitle", "organisation", "interests", "introduction", "email", "website")
    private val gson = Gson()

    fun encode(profile: NetworkingProfile): String {
        require(profile.fullName.isNotBlank())
        require(profile.publicFields.all { it in allowed })
        if ("website" in profile.publicFields) validateOptionalUrl(profile.website)
        val data = linkedMapOf<String, String>()
        listOf("fullName" to profile.fullName, "professionalTitle" to profile.professionalTitle,
            "organisation" to profile.organisation, "interests" to profile.interests,
            "introduction" to profile.introduction, "email" to profile.email, "website" to profile.website)
            .filter { (key, value) -> key in profile.publicFields && value.isNotBlank() }
            .forEach { (key, value) -> data[key] = value.trim() }
        require(data.values.all { it.length <= 1000 }) { "Profile fields must be 1000 characters or fewer." }
        val payload = gson.toJson(mapOf("type" to TYPE, "version" to VERSION, "profile" to data))
        require(payload.toByteArray(Charsets.UTF_8).size <= MAX_PAYLOAD_BYTES) { "The selected profile is too large for a QR code. Choose fewer public fields or shorten them." }
        return payload
    }

    fun decode(payload: String): SharedNetworkingProfile {
        require(payload.toByteArray(Charsets.UTF_8).size <= MAX_PAYLOAD_BYTES) { "QR information is too large." }
        try {
            val root = JsonParser.parseString(payload).asJsonObject
            require(root.keySet() == setOf("type", "version", "profile")) { "The networking QR structure is invalid." }
            require(root.get("type").asString == TYPE) { "This QR code is not a CyberWeek networking profile." }
            require(root.get("version").asInt == VERSION) { "This networking QR version is not supported." }
            val profile = root.getAsJsonObject("profile")
            require(profile.size() in 1..allowed.size) { "The networking profile is empty or invalid." }
            require(profile.keySet().all { it in allowed }) { "The profile contains unsupported fields." }
            require(profile.entrySet().all { it.value.isJsonPrimitive && it.value.asJsonPrimitive.isString }) { "Profile fields must be text." }
            val values = allowed.associateWith { key -> profile.get(key)?.asString.orEmpty() }
            require(values.values.all { it.length <= 1000 }) { "A profile field is too long." }
            require(values.getValue("fullName").isNotBlank()) { "A name is required in the profile." }
            validateOptionalUrl(values.getValue("website"))
            val email = values.getValue("email")
            require(email.isBlank() || email.matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))) { "The profile email is invalid." }
            return SharedNetworkingProfile(values.getValue("fullName").trim(), values.getValue("professionalTitle"),
                values.getValue("organisation"), values.getValue("interests"), values.getValue("introduction"),
                values.getValue("email"), values.getValue("website"))
        } catch (e: Exception) {
            if (e is IllegalArgumentException) throw e
            throw IllegalArgumentException("This QR code is malformed.", e)
        }
    }

    private fun validateOptionalUrl(value: String) {
        if (value.isBlank()) return
        val uri = try { java.net.URI(value) } catch (e: Exception) { throw IllegalArgumentException("The profile URL is invalid.", e) }
        require(uri.scheme in setOf("https", "http") && !uri.host.isNullOrBlank()) { "The profile URL is invalid." }
    }
}

fun NetworkingProfile.toEntity() = NetworkingProfileEntity(fullName = fullName.trim(), professionalTitle = professionalTitle.trim(),
    organisation = organisation.trim(), interests = interests.trim(), introduction = introduction.trim(), email = email.trim(),
    website = website.trim(), publicFields = publicFields.joinToString(","))

fun NetworkingProfileEntity.toModel() = NetworkingProfile(fullName, professionalTitle, organisation, interests, introduction,
    email, website, publicFields.split(',').filter(String::isNotBlank).toSet())

fun SharedNetworkingProfile.toEntity() = ConnectionEntity(stableId, fullName, professionalTitle, organisation, interests,
    introduction, email, website, System.currentTimeMillis())
