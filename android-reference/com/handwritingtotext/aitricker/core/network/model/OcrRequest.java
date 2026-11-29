package com.handwritingtotext.aitricker.core.network.model;

import defpackage.AbstractC1205eN;
import defpackage.AbstractC1742jh;
import defpackage.AbstractC1755jn0;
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
public final class OcrRequest {
    public static final int $stable = 0;

    @InterfaceC2357pi0("deviceId")
    private final String deviceId;

    @InterfaceC2357pi0("imageBase64")
    private final String imageBase64;

    @InterfaceC2357pi0("language")
    private final String language;

    public OcrRequest(String str, String str2, String str3) {
        this.imageBase64 = str;
        this.language = str2;
        this.deviceId = str3;
    }

    public static /* synthetic */ OcrRequest copy$default(OcrRequest ocrRequest, String str, String str2, String str3, int i, Object obj) {
        if ((i & 1) != 0) {
            str = ocrRequest.imageBase64;
        }
        if ((i & 2) != 0) {
            str2 = ocrRequest.language;
        }
        if ((i & 4) != 0) {
            str3 = ocrRequest.deviceId;
        }
        return ocrRequest.copy(str, str2, str3);
    }

    public final String component1() {
        return this.imageBase64;
    }

    public final String component2() {
        return this.language;
    }

    public final String component3() {
        return this.deviceId;
    }

    public final OcrRequest copy(String str, String str2, String str3) {
        return new OcrRequest(str, str2, str3);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof OcrRequest)) {
            return false;
        }
        OcrRequest ocrRequest = (OcrRequest) obj;
        return AbstractC1205eN.n(this.imageBase64, ocrRequest.imageBase64) && AbstractC1205eN.n(this.language, ocrRequest.language) && AbstractC1205eN.n(this.deviceId, ocrRequest.deviceId);
    }

    public final String getDeviceId() {
        return this.deviceId;
    }

    public final String getImageBase64() {
        return this.imageBase64;
    }

    public final String getLanguage() {
        return this.language;
    }

    public int hashCode() {
        return this.deviceId.hashCode() + AbstractC1755jn0.b(this.imageBase64.hashCode() * 31, 31, this.language);
    }

    public String toString() {
        String str = this.imageBase64;
        String str2 = this.language;
        return AbstractC1742jh.n(AbstractC1742jh.p("OcrRequest(imageBase64=", str, ", language=", str2, ", deviceId="), this.deviceId, ")");
    }
}
