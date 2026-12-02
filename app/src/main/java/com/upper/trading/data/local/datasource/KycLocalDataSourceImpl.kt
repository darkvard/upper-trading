package com.upper.trading.data.local.datasource

import android.content.Context
import com.upper.trading.di.qualifier.IoDispatcher
import com.upper.trading.domain.model.CachedKycSelfie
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

        if (documentType == KycPresignedDocumentType.SELFIE) {
            userSessionDataStorage.setKycSelfieLocalPath(targetFile.absolutePath)
            userSessionDataStorage.setKycSelfieFileKey(fileKey)
        }
        targetFile.absolutePath
    }

    override suspend fun getCachedSelfie(): CachedKycSelfie? = withContext(ioDispatcher) {
        val localPath = userSessionDataStorage.kycSelfieLocalPath.first()
        val fileKey = userSessionDataStorage.kycSelfieFileKey.first()
        if (localPath.isBlank() || fileKey.isBlank()) return@withContext null

        val file = File(localPath)
        if (!file.exists() || !file.isFile) return@withContext null

        val bytes = runCatching { file.readBytes() }.getOrNull()?.takeIf { it.isNotEmpty() }
            ?: return@withContext null
        CachedKycSelfie(
            fileKey = fileKey,
            localPath = localPath,
            bytes = bytes
        )
    }

    private companion object {
        const val KYC_IMAGE_DIR = "kyc"
    }
}
