package com.example.skillswap

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.*

object MLCVUtils {

    data class VerificationResult(
        val isVerified: Boolean,
        val message: String,
        val extractedText: String = ""
    )

    /**
     * OCR: Skill Verification with Name Check
     */
    fun verifySkillFromImage(
        bitmap: Bitmap,
        targetSkill: String,
        userName: String,
        onResult: (VerificationResult) -> Unit
    ) {
        val cleanName = userName.trim()
        val cleanSkill = targetSkill.trim()
        
        if (cleanName.length < 2 || cleanName.equals("User", ignoreCase = true)) {
            onResult(VerificationResult(false, "AI: Please update your real name in Profile first."))
            return
        }

        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val detectedText = visionText.text
                val detectedTextLower = detectedText.lowercase()
                
                // 1. Flexible Name Matching
                val cleanNameLower = cleanName.lowercase()
                val nameParts = cleanNameLower.split(" ", "-", ".").filter { it.length > 2 }
                val hasFullName = detectedTextLower.contains(cleanNameLower)
                val hasNameParts = nameParts.isNotEmpty() && nameParts.all { part -> 
                    detectedTextLower.contains(part) 
                }
                
                val hasName = hasFullName || hasNameParts

                // 2. Skill & Certificate Keywords
                val cleanSkillLower = cleanSkill.lowercase()
                val skillParts = cleanSkillLower.split(" ").filter { it.length > 3 }
                val hasFullSkill = if (cleanSkill.isNotBlank()) detectedTextLower.contains(cleanSkillLower) else false
                val hasSkillParts = skillParts.isNotEmpty() && skillParts.any { part -> 
                    detectedTextLower.contains(part) 
                }

                val hasCertKeywords = detectedTextLower.contains("certificate") ||
                        detectedTextLower.contains("completion") ||
                        detectedTextLower.contains("award") ||
                        detectedTextLower.contains("presented to") ||
                        detectedTextLower.contains("verified") ||
                        detectedTextLower.contains("achievement") ||
                        detectedTextLower.contains("diploma") ||
                        detectedTextLower.contains("training") ||
                        detectedTextLower.contains("course")
                
                // Final Decision: Success if name matches AND (skill matches OR certificate markers found)
                val isVerified = hasName && (hasFullSkill || hasSkillParts || hasCertKeywords)

                val message = if (isVerified) {
                    "MATCHED: Verification successful for $cleanName!"
                } else if (!hasName) {
                    "AI FAILED: Name '$cleanName' not found on the certificate. Ensure it matches your Profile name."
                } else {
                    "AI FAILED: Skill '$cleanSkill' or certificate markers not detected on this document."
                }

                onResult(VerificationResult(isVerified, message, detectedText))
            }
            .addOnFailureListener { 
                onResult(VerificationResult(false, "AI ERROR: Scan failed. ${it.localizedMessage}"))
            }
    }

    /**
     * ML: Dynamic Recommendation Engine
     */
    fun getSmartRecommendations(
        allSkills: List<Skill>,
        userInterests: List<String>
    ): List<Recommendation> {
        val results = mutableListOf<Recommendation>()
        
        for (skill in allSkills) {
            var score = 0
            var reason = ""
            for (interest in userInterests) {
                if (skill.skillName.equals(interest, ignoreCase = true)) {
                    score += 90
                    reason = "Top Match: This is one of your primary interests!"
                } else if (skill.skillName.contains(interest, ignoreCase = true)) {
                    score += 60
                    reason = "Related to your interest in $interest."
                } else if (interest.contains(skill.category, ignoreCase = true)) {
                    score += 40
                    reason = "Matches your category interest: $interest."
                }
            }
            
            if (score >= 50) {
                val matchPercent = if (score > 99) 99 else score
                results.add(Recommendation(
                    userName = skill.userName,
                    skillName = skill.skillName,
                    matchScore = "$matchPercent% MATCH",
                    reason = reason
                ))
            }
        }
        
        if (results.isEmpty()) {
            return listOf(
                Recommendation("AI Assistant", "Skill Networking", "90% MATCH", "Great for new users!"),
                Recommendation("System", "Effective Communication", "85% MATCH", "Essential for talent hubs.")
            )
        }

        return results.sortedByDescending { it.matchScore.filter { c -> c.isDigit() }.toIntOrNull() ?: 0 }.take(5)
    }
}
