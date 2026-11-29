package com.handwritingtotext.aitricker.core.network.model;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1205eN;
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
public final class PdfExportResponse {
    public static final int $stable = 0;

    @InterfaceC2357pi0("error")
    private final String error;

    @InterfaceC2357pi0("pdfRemaining")
    private final Integer pdfRemaining;

    @InterfaceC2357pi0("pdfUsedToday")
    private final Integer pdfUsedToday;

    @InterfaceC2357pi0("success")
    private final boolean success;

    public PdfExportResponse(boolean z, String str, Integer num, Integer num2) {
        this.success = z;
        this.error = str;
        this.pdfUsedToday = num;
        this.pdfRemaining = num2;
    }

    public static /* synthetic */ PdfExportResponse copy$default(PdfExportResponse pdfExportResponse, boolean z, String str, Integer num, Integer num2, int i, Object obj) {
        if ((i & 1) != 0) {
            z = pdfExportResponse.success;
        }
        if ((i & 2) != 0) {
            str = pdfExportResponse.error;
        }
        if ((i & 4) != 0) {
            num = pdfExportResponse.pdfUsedToday;
        }
        if ((i & 8) != 0) {
            num2 = pdfExportResponse.pdfRemaining;
        }
        return pdfExportResponse.copy(z, str, num, num2);
    }

    public final boolean component1() {
        return this.success;
    }

    public final String component2() {
        return this.error;
    }

    public final Integer component3() {
        return this.pdfUsedToday;
    }

    public final Integer component4() {
        return this.pdfRemaining;
    }

    public final PdfExportResponse copy(boolean z, String str, Integer num, Integer num2) {
        return new PdfExportResponse(z, str, num, num2);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PdfExportResponse)) {
            return false;
        }
        PdfExportResponse pdfExportResponse = (PdfExportResponse) obj;
        return this.success == pdfExportResponse.success && AbstractC1205eN.n(this.error, pdfExportResponse.error) && AbstractC1205eN.n(this.pdfUsedToday, pdfExportResponse.pdfUsedToday) && AbstractC1205eN.n(this.pdfRemaining, pdfExportResponse.pdfRemaining);
    }

    public final String getError() {
        return this.error;
    }

    public final Integer getPdfRemaining() {
        return this.pdfRemaining;
    }

    public final Integer getPdfUsedToday() {
        return this.pdfUsedToday;
    }

    public final boolean getSuccess() {
        return this.success;
    }

    public int hashCode() {
        int iHashCode = Boolean.hashCode(this.success) * 31;
        String str = this.error;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        Integer num = this.pdfUsedToday;
        int iHashCode3 = (iHashCode2 + (num == null ? 0 : num.hashCode())) * 31;
        Integer num2 = this.pdfRemaining;
        return iHashCode3 + (num2 != null ? num2.hashCode() : 0);
    }

    public String toString() {
        return "PdfExportResponse(success=" + this.success + ", error=" + this.error + ", pdfUsedToday=" + this.pdfUsedToday + ", pdfRemaining=" + this.pdfRemaining + ")";
    }

    public /* synthetic */ PdfExportResponse(boolean z, String str, Integer num, Integer num2, int i, AbstractC0571Ts abstractC0571Ts) {
        this(z, (i & 2) != 0 ? null : str, (i & 4) != 0 ? null : num, (i & 8) != 0 ? null : num2);
    }
}
