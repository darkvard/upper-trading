package com.upper.trading.data.local.datasource

import android.content.Context
import com.upper.trading.di.qualifier.IoDispatcher
import com.upper.trading.domain.model.CachedKycDocuments
import com.upper.trading.domain.model.CachedKycSelfie
import com.upper.trading.domain.model.KycIdDocumentType
import com.upper.trading.domain.model.KycPresignedDocumentType
import com.upper.trading.domain.storage.UserSessionDataStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KycLocalDataSourceImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val userSessionDataStorage: UserSessionDataStorage
) : KycLocalDataSource {

    override val kycTier: Flow<String> = userSessionDataStorage.kycTier

    override val savedSelfiePath: Flow<String> = userSessionDataStorage.kycSelfieLocalPath

    override suspend fun setKycTier(kycTier: String) {
        userSessionDataStorage.setKycTier(kycTier)
    }

    override suspend fun saveKycImage(
        documentType: KycPresignedDocumentType,
        fileKey: String,
        bytes: ByteArray
    ): String = withContext(ioDispatcher) {
        val kycDir = File(context.filesDir, KYC_IMAGE_DIR).apply { mkdirs() }
        val fileName = "${documentType.name.lowercase()}_latest.jpg"
        val targetFile = File(kycDir, fileName)
        targetFile.writeBytes(bytes)

        when (documentType) {
            KycPresignedDocumentType.SELFIE -> {
                userSessionDataStorage.setKycSelfieLocalPath(targetFile.absolutePath)
                userSessionDataStorage.setKycSelfieFileKey(fileKey)
            }

            KycPresignedDocumentType.ID_FRONT -> {
                userSessionDataStorage.setKycIdFrontLocalPath(targetFile.absolutePath)
                userSessionDataStorage.setKycIdFrontFileKey(fileKey)
            }

            KycPresignedDocumentType.ID_BACK -> {
                userSessionDataStorage.setKycIdBackLocalPath(targetFile.absolutePath)
                userSessionDataStorage.setKycIdBackFileKey(fileKey)
            }
        }
        targetFile.absolutePath
    }

    override suspend fun getCachedSelfie(): CachedKycSelfie? = withContext(ioDispatcher) {
        val localPath = userSessionDataStorage.kycSelfieLocalPath.first()
        val fileKey = userSessionDataStorage.kycSelfieFileKey.first()
        if (localPath.isBlank() || fileKey.isBlank()) return@withContext null

        val bytes = readCachedFileBytes(localPath) ?: return@withContext null
        CachedKycSelfie(
            fileKey = fileKey,
            localPath = localPath,
            bytes = bytes
        )
    }

    override suspend fun saveSubmittedDocumentMetadata(
        documentType: KycIdDocumentType,
        signature: String
    ) {
        userSessionDataStorage.setKycDocumentType(documentType.name)
        userSessionDataStorage.setKycSubmittedSignature(signature)
    }

    override suspend fun getCachedDocuments(): CachedKycDocuments? = withContext(ioDispatcher) {
        val rawDocType = userSessionDataStorage.kycDocumentType.first()
        val docType = KycIdDocumentType.entries.find { it.name == rawDocType }
            ?: return@withContext null

        val frontKey = userSessionDataStorage.kycIdFrontFileKey.first().ifBlank { null }
        val frontPath = userSessionDataStorage.kycIdFrontLocalPath.first()
        val frontBytes = readCachedFileBytes(frontPath) ?: return@withContext null

        val backKey = userSessionDataStorage.kycIdBackFileKey.first().ifBlank { null }
        val backPath = userSessionDataStorage.kycIdBackLocalPath.first()
        val backBytes = readCachedFileBytes(backPath)

        if (docType != KycIdDocumentType.PASSPORT && backBytes == null) {
            return@withContext null
        }

        CachedKycDocuments(
            documentType = docType,
            frontKey = frontKey,
            frontBytes = frontBytes,
            backKey = if (docType == KycIdDocumentType.PASSPORT) null else backKey,
            backBytes = if (docType == KycIdDocumentType.PASSPORT) null else backBytes,
            submittedSignature = userSessionDataStorage.kycSubmittedSignature.first()
        )
    }

    private fun readCachedFileBytes(path: String): ByteArray? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists() || !file.isFile) return null
        return runCatching { file.readBytes() }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private companion object {
        const val KYC_IMAGE_DIR = "kyc"
    }
}
