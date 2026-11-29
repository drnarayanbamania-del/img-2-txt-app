package com.handwritingtotext.aitricker.core.network.model;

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
public final class PdfExportRequest {
    public static final int $stable = 0;

    @InterfaceC2357pi0("deviceId")
    private final String deviceId;

    public PdfExportRequest(String str) {
        this.deviceId = str;
    }

    public static /* synthetic */ PdfExportRequest copy$default(PdfExportRequest pdfExportRequest, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            str = pdfExportRequest.deviceId;
        }
        return pdfExportRequest.copy(str);
    }

    public final String component1() {
        return this.deviceId;
    }

    public final PdfExportRequest copy(String str) {
        return new PdfExportRequest(str);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        return (obj instanceof PdfExportRequest) && AbstractC1205eN.n(this.deviceId, ((PdfExportRequest) obj).deviceId);
    }

    public final String getDeviceId() {
        return this.deviceId;
    }

    public int hashCode() {
        return this.deviceId.hashCode();
    }

    public String toString() {
        return SA.h("PdfExportRequest(deviceId=", this.deviceId, ")");
    }
}
