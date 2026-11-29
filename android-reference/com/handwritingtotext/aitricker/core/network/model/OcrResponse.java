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
public final class OcrResponse {
    public static final int $stable = 0;

    @InterfaceC2357pi0("dailyScanLimit")
    private final Integer dailyScanLimit;

    @InterfaceC2357pi0("dailyScansUsed")
    private final Integer dailyScansUsed;

    @InterfaceC2357pi0("error")
    private final String error;

    @InterfaceC2357pi0("scanCount")
    private final Integer scanCount;

    @InterfaceC2357pi0("scansRemaining")
    private final Integer scansRemaining;

    @InterfaceC2357pi0("success")
    private final boolean success;

    @InterfaceC2357pi0("text")
    private final String text;

    @InterfaceC2357pi0("tier")
    private final String tier;

    public OcrResponse(boolean z, String str, String str2, String str3, Integer num, Integer num2, Integer num3, Integer num4) {
        this.success = z;
        this.text = str;
        this.error = str2;
        this.tier = str3;
        this.scanCount = num;
        this.scansRemaining = num2;
        this.dailyScansUsed = num3;
        this.dailyScanLimit = num4;
    }

    public static /* synthetic */ OcrResponse copy$default(OcrResponse ocrResponse, boolean z, String str, String str2, String str3, Integer num, Integer num2, Integer num3, Integer num4, int i, Object obj) {
        if ((i & 1) != 0) {
            z = ocrResponse.success;
        }
        if ((i & 2) != 0) {
            str = ocrResponse.text;
        }
        if ((i & 4) != 0) {
            str2 = ocrResponse.error;
        }
        if ((i & 8) != 0) {
            str3 = ocrResponse.tier;
        }
        if ((i & 16) != 0) {
            num = ocrResponse.scanCount;
        }
        if ((i & 32) != 0) {
            num2 = ocrResponse.scansRemaining;
        }
        if ((i & 64) != 0) {
            num3 = ocrResponse.dailyScansUsed;
        }
        if ((i & 128) != 0) {
            num4 = ocrResponse.dailyScanLimit;
        }
        Integer num5 = num3;
        Integer num6 = num4;
        Integer num7 = num;
        Integer num8 = num2;
        return ocrResponse.copy(z, str, str2, str3, num7, num8, num5, num6);
    }

    public final boolean component1() {
        return this.success;
    }

    public final String component2() {
        return this.text;
    }

    public final String component3() {
        return this.error;
    }

    public final String component4() {
        return this.tier;
    }

    public final Integer component5() {
        return this.scanCount;
    }

    public final Integer component6() {
        return this.scansRemaining;
    }

    public final Integer component7() {
        return this.dailyScansUsed;
    }

    public final Integer component8() {
        return this.dailyScanLimit;
    }

    public final OcrResponse copy(boolean z, String str, String str2, String str3, Integer num, Integer num2, Integer num3, Integer num4) {
        return new OcrResponse(z, str, str2, str3, num, num2, num3, num4);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof OcrResponse)) {
            return false;
        }
        OcrResponse ocrResponse = (OcrResponse) obj;
        return this.success == ocrResponse.success && AbstractC1205eN.n(this.text, ocrResponse.text) && AbstractC1205eN.n(this.error, ocrResponse.error) && AbstractC1205eN.n(this.tier, ocrResponse.tier) && AbstractC1205eN.n(this.scanCount, ocrResponse.scanCount) && AbstractC1205eN.n(this.scansRemaining, ocrResponse.scansRemaining) && AbstractC1205eN.n(this.dailyScansUsed, ocrResponse.dailyScansUsed) && AbstractC1205eN.n(this.dailyScanLimit, ocrResponse.dailyScanLimit);
    }

    public final Integer getDailyScanLimit() {
        return this.dailyScanLimit;
    }

    public final Integer getDailyScansUsed() {
        return this.dailyScansUsed;
    }

    public final String getError() {
        return this.error;
    }

    public final Integer getScanCount() {
        return this.scanCount;
    }

    public final Integer getScansRemaining() {
        return this.scansRemaining;
    }

    public final boolean getSuccess() {
        return this.success;
    }

    public final String getText() {
        return this.text;
    }

    public final String getTier() {
        return this.tier;
    }

    public int hashCode() {
        int iHashCode = Boolean.hashCode(this.success) * 31;
        String str = this.text;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.error;
        int iHashCode3 = (iHashCode2 + (str2 == null ? 0 : str2.hashCode())) * 31;
        String str3 = this.tier;
        int iHashCode4 = (iHashCode3 + (str3 == null ? 0 : str3.hashCode())) * 31;
        Integer num = this.scanCount;
        int iHashCode5 = (iHashCode4 + (num == null ? 0 : num.hashCode())) * 31;
        Integer num2 = this.scansRemaining;
        int iHashCode6 = (iHashCode5 + (num2 == null ? 0 : num2.hashCode())) * 31;
        Integer num3 = this.dailyScansUsed;
        int iHashCode7 = (iHashCode6 + (num3 == null ? 0 : num3.hashCode())) * 31;
        Integer num4 = this.dailyScanLimit;
        return iHashCode7 + (num4 != null ? num4.hashCode() : 0);
    }

    public String toString() {
        return "OcrResponse(success=" + this.success + ", text=" + this.text + ", error=" + this.error + ", tier=" + this.tier + ", scanCount=" + this.scanCount + ", scansRemaining=" + this.scansRemaining + ", dailyScansUsed=" + this.dailyScansUsed + ", dailyScanLimit=" + this.dailyScanLimit + ")";
    }

    public /* synthetic */ OcrResponse(boolean z, String str, String str2, String str3, Integer num, Integer num2, Integer num3, Integer num4, int i, AbstractC0571Ts abstractC0571Ts) {
        this(z, str, str2, (i & 8) != 0 ? null : str3, (i & 16) != 0 ? null : num, (i & 32) != 0 ? null : num2, (i & 64) != 0 ? null : num3, (i & 128) != 0 ? null : num4);
    }
}
