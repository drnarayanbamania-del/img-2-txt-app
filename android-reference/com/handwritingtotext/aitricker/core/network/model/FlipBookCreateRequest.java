package com.handwritingtotext.aitricker.core.network.model;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1205eN;
import defpackage.InterfaceC2357pi0;
import defpackage.SA;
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
public final class FlipBookCreateRequest {
    public static final int $stable = 0;

    @InterfaceC2357pi0("deviceId")
    private final String deviceId;

    @InterfaceC2357pi0("folderId")
    private final long folderId;

    @InterfaceC2357pi0("serverKey")
    private final String serverKey;

    public FlipBookCreateRequest(String str, long j, String str2) {
        this.deviceId = str;
        this.folderId = j;
        this.serverKey = str2;
    }

    public static /* synthetic */ FlipBookCreateRequest copy$default(FlipBookCreateRequest flipBookCreateRequest, String str, long j, String str2, int i, Object obj) {
        if ((i & 1) != 0) {
            str = flipBookCreateRequest.deviceId;
        }
        if ((i & 2) != 0) {
            j = flipBookCreateRequest.folderId;
        }
        if ((i & 4) != 0) {
            str2 = flipBookCreateRequest.serverKey;
        }
        return flipBookCreateRequest.copy(str, j, str2);
    }

    public final String component1() {
        return this.deviceId;
    }

    public final long component2() {
        return this.folderId;
    }

    public final String component3() {
        return this.serverKey;
    }

    public final FlipBookCreateRequest copy(String str, long j, String str2) {
        return new FlipBookCreateRequest(str, j, str2);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FlipBookCreateRequest)) {
            return false;
        }
        FlipBookCreateRequest flipBookCreateRequest = (FlipBookCreateRequest) obj;
        return AbstractC1205eN.n(this.deviceId, flipBookCreateRequest.deviceId) && this.folderId == flipBookCreateRequest.folderId && AbstractC1205eN.n(this.serverKey, flipBookCreateRequest.serverKey);
    }

    public final String getDeviceId() {
        return this.deviceId;
    }

    public final long getFolderId() {
        return this.folderId;
    }

    public final String getServerKey() {
        return this.serverKey;
    }

    public int hashCode() {
        int iD = SA.d(this.deviceId.hashCode() * 31, 31, this.folderId);
        String str = this.serverKey;
        return iD + (str == null ? 0 : str.hashCode());
    }

    public String toString() {
        return "FlipBookCreateRequest(deviceId=" + this.deviceId + ", folderId=" + this.folderId + ", serverKey=" + this.serverKey + ")";
    }

    public /* synthetic */ FlipBookCreateRequest(String str, long j, String str2, int i, AbstractC0571Ts abstractC0571Ts) {
        this(str, j, (i & 4) != 0 ? null : str2);
    }
}
