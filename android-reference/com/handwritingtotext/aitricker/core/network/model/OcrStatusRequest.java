package com.handwritingtotext.aitricker.core.network.model;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1205eN;
import defpackage.AbstractC1742jh;
import defpackage.InterfaceC2357pi0;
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
public final class OcrStatusRequest {
    public static final int $stable = 0;

    @InterfaceC2357pi0("deviceId")
    private final String deviceId;

    @InterfaceC2357pi0("hasActivePurchase")
    private final Boolean hasActivePurchase;

    @InterfaceC2357pi0("legacyDeviceId")
    private final String legacyDeviceId;

    public OcrStatusRequest(String str, String str2, Boolean bool) {
        this.deviceId = str;
        this.legacyDeviceId = str2;
        this.hasActivePurchase = bool;
    }

    public static /* synthetic */ OcrStatusRequest copy$default(OcrStatusRequest ocrStatusRequest, String str, String str2, Boolean bool, int i, Object obj) {
        if ((i & 1) != 0) {
            str = ocrStatusRequest.deviceId;
        }
        if ((i & 2) != 0) {
            str2 = ocrStatusRequest.legacyDeviceId;
        }
        if ((i & 4) != 0) {
            bool = ocrStatusRequest.hasActivePurchase;
        }
        return ocrStatusRequest.copy(str, str2, bool);
    }

    public final String component1() {
        return this.deviceId;
    }

    public final String component2() {
        return this.legacyDeviceId;
    }

    public final Boolean component3() {
        return this.hasActivePurchase;
    }

    public final OcrStatusRequest copy(String str, String str2, Boolean bool) {
        return new OcrStatusRequest(str, str2, bool);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof OcrStatusRequest)) {
            return false;
        }
        OcrStatusRequest ocrStatusRequest = (OcrStatusRequest) obj;
        return AbstractC1205eN.n(this.deviceId, ocrStatusRequest.deviceId) && AbstractC1205eN.n(this.legacyDeviceId, ocrStatusRequest.legacyDeviceId) && AbstractC1205eN.n(this.hasActivePurchase, ocrStatusRequest.hasActivePurchase);
    }

    public final String getDeviceId() {
        return this.deviceId;
    }

    public final Boolean getHasActivePurchase() {
        return this.hasActivePurchase;
    }

    public final String getLegacyDeviceId() {
        return this.legacyDeviceId;
    }

    public int hashCode() {
        int iHashCode = this.deviceId.hashCode() * 31;
        String str = this.legacyDeviceId;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        Boolean bool = this.hasActivePurchase;
        return iHashCode2 + (bool != null ? bool.hashCode() : 0);
    }

    public String toString() {
        String str = this.deviceId;
        String str2 = this.legacyDeviceId;
        Boolean bool = this.hasActivePurchase;
        StringBuilder sbP = AbstractC1742jh.p("OcrStatusRequest(deviceId=", str, ", legacyDeviceId=", str2, ", hasActivePurchase=");
        sbP.append(bool);
        sbP.append(")");
        return sbP.toString();
    }

    public /* synthetic */ OcrStatusRequest(String str, String str2, Boolean bool, int i, AbstractC0571Ts abstractC0571Ts) {
        this(str, (i & 2) != 0 ? null : str2, (i & 4) != 0 ? null : bool);
    }
}
