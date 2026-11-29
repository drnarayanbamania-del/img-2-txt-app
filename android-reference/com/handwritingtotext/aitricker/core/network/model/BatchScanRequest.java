package com.handwritingtotext.aitricker.core.network.model;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1205eN;
import defpackage.AbstractC1755jn0;
import defpackage.InterfaceC2357pi0;
import java.util.List;
import kotlin.Metadata;

/*  JADX ERROR: Error in decompile pass: KotlinMetadataDecompile
    java.lang.IllegalArgumentException: Provided Metadata instance does not have metadataVersion in it and therefore is malformed and cannot be read.
    	at kotlin.metadata.jvm.internal.JvmReadUtils.checkMetadataVersionForRead(JvmReadUtils.kt:79)
    	at kotlin.metadata.jvm.internal.JvmReadUtils.readMetadataImpl$org_jetbrains_kotlin_kotlin_metadata_jvm(JvmReadUtils.kt:46)
    	at kotlin.metadata.jvm.KotlinClassMetadata$Companion.readLenient(KotlinClassMetadata.kt:418)
    	at jadx.plugins.kotlin.metadata.utils.KotlinMetadataExtKt.getKotlinClassMetadata(KotlinMetadataExt.kt:68)
    	at jadx.plugins.kotlin.metadata.utils.KmClassWrapper$Companion.getWrapper(KmClassWrapper.kt:31)
    	at jadx.plugins.kotlin.metadata.pass.KotlinMetadataDecompilePass.visit(KotlinMetadataDecompilePass.kt:33)
    */
/* JADX INFO: loaded from: classes.dex */
@Metadata
public final class BatchScanRequest {
    public static final int $stable = 8;

    @InterfaceC2357pi0("deviceId")
    private final String deviceId;

    @InterfaceC2357pi0("folderKey")
    private final String folderKey;

    @InterfaceC2357pi0("images")
    private final List<String> images;

    @InterfaceC2357pi0("isExistingBatch")
    private final boolean isExistingBatch;

    @InterfaceC2357pi0("isFirstPage")
    private final boolean isFirstPage;

    @InterfaceC2357pi0("language")
    private final String language;

    @InterfaceC2357pi0("pool")
    private final String pool;

    @InterfaceC2357pi0("targetFolderId")
    private final Long targetFolderId;

    public BatchScanRequest(List<String> list, String str, String str2, boolean z, boolean z2, Long l, String str3, String str4) {
        this.images = list;
        this.language = str;
        this.deviceId = str2;
        this.isFirstPage = z;
        this.isExistingBatch = z2;
        this.targetFolderId = l;
        this.folderKey = str3;
        this.pool = str4;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ BatchScanRequest copy$default(BatchScanRequest batchScanRequest, List list, String str, String str2, boolean z, boolean z2, Long l, String str3, String str4, int i, Object obj) {
        if ((i & 1) != 0) {
            list = batchScanRequest.images;
        }
        if ((i & 2) != 0) {
            str = batchScanRequest.language;
        }
        if ((i & 4) != 0) {
            str2 = batchScanRequest.deviceId;
        }
        if ((i & 8) != 0) {
            z = batchScanRequest.isFirstPage;
        }
        if ((i & 16) != 0) {
            z2 = batchScanRequest.isExistingBatch;
        }
        if ((i & 32) != 0) {
            l = batchScanRequest.targetFolderId;
        }
        if ((i & 64) != 0) {
            str3 = batchScanRequest.folderKey;
        }
        if ((i & 128) != 0) {
            str4 = batchScanRequest.pool;
        }
        String str5 = str3;
        String str6 = str4;
        boolean z3 = z2;
        Long l2 = l;
        return batchScanRequest.copy(list, str, str2, z, z3, l2, str5, str6);
    }

    public final List<String> component1() {
        return this.images;
    }

    public final String component2() {
        return this.language;
    }

    public final String component3() {
        return this.deviceId;
    }

    public final boolean component4() {
        return this.isFirstPage;
    }

    public final boolean component5() {
        return this.isExistingBatch;
    }

    public final Long component6() {
        return this.targetFolderId;
    }

    public final String component7() {
        return this.folderKey;
    }

    public final String component8() {
        return this.pool;
    }

    public final BatchScanRequest copy(List<String> list, String str, String str2, boolean z, boolean z2, Long l, String str3, String str4) {
        return new BatchScanRequest(list, str, str2, z, z2, l, str3, str4);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BatchScanRequest)) {
            return false;
        }
        BatchScanRequest batchScanRequest = (BatchScanRequest) obj;
        return AbstractC1205eN.n(this.images, batchScanRequest.images) && AbstractC1205eN.n(this.language, batchScanRequest.language) && AbstractC1205eN.n(this.deviceId, batchScanRequest.deviceId) && this.isFirstPage == batchScanRequest.isFirstPage && this.isExistingBatch == batchScanRequest.isExistingBatch && AbstractC1205eN.n(this.targetFolderId, batchScanRequest.targetFolderId) && AbstractC1205eN.n(this.folderKey, batchScanRequest.folderKey) && AbstractC1205eN.n(this.pool, batchScanRequest.pool);
    }

    public final String getDeviceId() {
        return this.deviceId;
    }

    public final String getFolderKey() {
        return this.folderKey;
    }

    public final List<String> getImages() {
        return this.images;
    }

    public final String getLanguage() {
        return this.language;
    }

    public final String getPool() {
        return this.pool;
    }

    public final Long getTargetFolderId() {
        return this.targetFolderId;
    }

    public int hashCode() {
        int iC = AbstractC1755jn0.c(AbstractC1755jn0.c(AbstractC1755jn0.b(AbstractC1755jn0.b(this.images.hashCode() * 31, 31, this.language), 31, this.deviceId), 31, this.isFirstPage), 31, this.isExistingBatch);
        Long l = this.targetFolderId;
        int iHashCode = (iC + (l == null ? 0 : l.hashCode())) * 31;
        String str = this.folderKey;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.pool;
        return iHashCode2 + (str2 != null ? str2.hashCode() : 0);
    }

    public final boolean isExistingBatch() {
        return this.isExistingBatch;
    }

    public final boolean isFirstPage() {
        return this.isFirstPage;
    }

    public String toString() {
        return "BatchScanRequest(images=" + this.images + ", language=" + this.language + ", deviceId=" + this.deviceId + ", isFirstPage=" + this.isFirstPage + ", isExistingBatch=" + this.isExistingBatch + ", targetFolderId=" + this.targetFolderId + ", folderKey=" + this.folderKey + ", pool=" + this.pool + ")";
    }

    public /* synthetic */ BatchScanRequest(List list, String str, String str2, boolean z, boolean z2, Long l, String str3, String str4, int i, AbstractC0571Ts abstractC0571Ts) {
        this(list, str, str2, (i & 8) != 0 ? true : z, (i & 16) != 0 ? false : z2, (i & 32) != 0 ? null : l, (i & 64) != 0 ? null : str3, (i & 128) != 0 ? null : str4);
    }
}
