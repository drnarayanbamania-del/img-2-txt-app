package com.handwritingtotext.aitricker.core.network.model;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1205eN;
import defpackage.AbstractC1755jn0;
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
public final class OcrStatusResponse {
    public static final int $stable = 0;

    @InterfaceC2357pi0("batchPageLimit")
    private final int batchPageLimit;

    @InterfaceC2357pi0("batchPagesRemaining")
    private final int batchPagesRemaining;

    @InterfaceC2357pi0("batchPagesUsed")
    private final int batchPagesUsed;

    @InterfaceC2357pi0("batchTrialLimit")
    private final int batchTrialLimit;

    @InterfaceC2357pi0("batchesRemaining")
    private final int batchesRemaining;

    @InterfaceC2357pi0("batchesUsed")
    private final int batchesUsed;

    @InterfaceC2357pi0("dailyBatchFolderLimit")
    private final int dailyBatchFolderLimit;

    @InterfaceC2357pi0("dailyBatchFolders")
    private final int dailyBatchFolders;

    @InterfaceC2357pi0("dailyBatchPageLimit")
    private final int dailyBatchPageLimit;

    @InterfaceC2357pi0("dailyBatchPages")
    private final int dailyBatchPages;

    @InterfaceC2357pi0("dailyFlipBookFolderLimit")
    private final int dailyFlipBookFolderLimit;

    @InterfaceC2357pi0("dailyFlipBookFolders")
    private final int dailyFlipBookFolders;

    @InterfaceC2357pi0("dailyFlipBookPageLimit")
    private final int dailyFlipBookPageLimit;

    @InterfaceC2357pi0("dailyFlipBookPages")
    private final int dailyFlipBookPages;

    @InterfaceC2357pi0("dailyScanLimit")
    private final int dailyScanLimit;

    @InterfaceC2357pi0("dailyScansUsed")
    private final int dailyScansUsed;

    @InterfaceC2357pi0("flipBookPageLimit")
    private final int flipBookPageLimit;

    @InterfaceC2357pi0("flipBookPagesRemaining")
    private final int flipBookPagesRemaining;

    @InterfaceC2357pi0("flipBookPagesUsed")
    private final int flipBookPagesUsed;

    @InterfaceC2357pi0("flipBookTrialLimit")
    private final int flipBookTrialLimit;

    @InterfaceC2357pi0("flipBooksRemaining")
    private final int flipBooksRemaining;

    @InterfaceC2357pi0("flipBooksUsed")
    private final int flipBooksUsed;

    @InterfaceC2357pi0("minVersionCode")
    private final int minVersionCode;

    @InterfaceC2357pi0("pdfLimit")
    private final int pdfLimit;

    @InterfaceC2357pi0("pdfRemaining")
    private final int pdfRemaining;

    @InterfaceC2357pi0("pdfUsedToday")
    private final int pdfUsedToday;

    @InterfaceC2357pi0("scanCount")
    private final int scanCount;

    @InterfaceC2357pi0("scanLimit")
    private final int scanLimit;

    @InterfaceC2357pi0("scansRemaining")
    private final int scansRemaining;

    @InterfaceC2357pi0("tier")
    private final String tier;

    public OcrStatusResponse() {
        this(0, null, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1073741823, null);
    }

    public static /* synthetic */ OcrStatusResponse copy$default(OcrStatusResponse ocrStatusResponse, int i, String str, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23, int i24, int i25, int i26, int i27, int i28, int i29, int i30, Object obj) {
        int i31;
        int i32;
        int i33 = (i30 & 1) != 0 ? ocrStatusResponse.minVersionCode : i;
        String str2 = (i30 & 2) != 0 ? ocrStatusResponse.tier : str;
        int i34 = (i30 & 4) != 0 ? ocrStatusResponse.scanCount : i2;
        int i35 = (i30 & 8) != 0 ? ocrStatusResponse.scanLimit : i3;
        int i36 = (i30 & 16) != 0 ? ocrStatusResponse.scansRemaining : i4;
        int i37 = (i30 & 32) != 0 ? ocrStatusResponse.pdfUsedToday : i5;
        int i38 = (i30 & 64) != 0 ? ocrStatusResponse.pdfLimit : i6;
        int i39 = (i30 & 128) != 0 ? ocrStatusResponse.pdfRemaining : i7;
        int i40 = (i30 & 256) != 0 ? ocrStatusResponse.batchesUsed : i8;
        int i41 = (i30 & 512) != 0 ? ocrStatusResponse.batchTrialLimit : i9;
        int i42 = (i30 & 1024) != 0 ? ocrStatusResponse.batchesRemaining : i10;
        int i43 = (i30 & 2048) != 0 ? ocrStatusResponse.flipBooksUsed : i11;
        int i44 = (i30 & 4096) != 0 ? ocrStatusResponse.flipBookTrialLimit : i12;
        int i45 = (i30 & 8192) != 0 ? ocrStatusResponse.flipBooksRemaining : i13;
        int i46 = i33;
        int i47 = (i30 & 16384) != 0 ? ocrStatusResponse.batchPagesUsed : i14;
        int i48 = (i30 & 32768) != 0 ? ocrStatusResponse.batchPageLimit : i15;
        int i49 = (i30 & 65536) != 0 ? ocrStatusResponse.batchPagesRemaining : i16;
        int i50 = (i30 & 131072) != 0 ? ocrStatusResponse.flipBookPagesUsed : i17;
        int i51 = (i30 & 262144) != 0 ? ocrStatusResponse.flipBookPageLimit : i18;
        int i52 = (i30 & 524288) != 0 ? ocrStatusResponse.flipBookPagesRemaining : i19;
        int i53 = (i30 & 1048576) != 0 ? ocrStatusResponse.dailyScansUsed : i20;
        int i54 = (i30 & 2097152) != 0 ? ocrStatusResponse.dailyScanLimit : i21;
        int i55 = (i30 & 4194304) != 0 ? ocrStatusResponse.dailyBatchFolders : i22;
        int i56 = (i30 & 8388608) != 0 ? ocrStatusResponse.dailyBatchFolderLimit : i23;
        int i57 = (i30 & 16777216) != 0 ? ocrStatusResponse.dailyBatchPages : i24;
        int i58 = (i30 & 33554432) != 0 ? ocrStatusResponse.dailyBatchPageLimit : i25;
        int i59 = (i30 & 67108864) != 0 ? ocrStatusResponse.dailyFlipBookFolders : i26;
        int i60 = (i30 & 134217728) != 0 ? ocrStatusResponse.dailyFlipBookFolderLimit : i27;
        int i61 = (i30 & 268435456) != 0 ? ocrStatusResponse.dailyFlipBookPages : i28;
        if ((i30 & 536870912) != 0) {
            i32 = i61;
            i31 = ocrStatusResponse.dailyFlipBookPageLimit;
        } else {
            i31 = i29;
            i32 = i61;
        }
        return ocrStatusResponse.copy(i46, str2, i34, i35, i36, i37, i38, i39, i40, i41, i42, i43, i44, i45, i47, i48, i49, i50, i51, i52, i53, i54, i55, i56, i57, i58, i59, i60, i32, i31);
    }

    public final int component1() {
        return this.minVersionCode;
    }

    public final int component10() {
        return this.batchTrialLimit;
    }

    public final int component11() {
        return this.batchesRemaining;
    }

    public final int component12() {
        return this.flipBooksUsed;
    }

    public final int component13() {
        return this.flipBookTrialLimit;
    }

    public final int component14() {
        return this.flipBooksRemaining;
    }

    public final int component15() {
        return this.batchPagesUsed;
    }

    public final int component16() {
        return this.batchPageLimit;
    }

    public final int component17() {
        return this.batchPagesRemaining;
    }

    public final int component18() {
        return this.flipBookPagesUsed;
    }

    public final int component19() {
        return this.flipBookPageLimit;
    }

    public final String component2() {
        return this.tier;
    }

    public final int component20() {
        return this.flipBookPagesRemaining;
    }

    public final int component21() {
        return this.dailyScansUsed;
    }

    public final int component22() {
        return this.dailyScanLimit;
    }

    public final int component23() {
        return this.dailyBatchFolders;
    }

    public final int component24() {
        return this.dailyBatchFolderLimit;
    }

    public final int component25() {
        return this.dailyBatchPages;
    }

    public final int component26() {
        return this.dailyBatchPageLimit;
    }

    public final int component27() {
        return this.dailyFlipBookFolders;
    }

    public final int component28() {
        return this.dailyFlipBookFolderLimit;
    }

    public final int component29() {
        return this.dailyFlipBookPages;
    }

    public final int component3() {
        return this.scanCount;
    }

    public final int component30() {
        return this.dailyFlipBookPageLimit;
    }

    public final int component4() {
        return this.scanLimit;
    }

    public final int component5() {
        return this.scansRemaining;
    }

    public final int component6() {
        return this.pdfUsedToday;
    }

    public final int component7() {
        return this.pdfLimit;
    }

    public final int component8() {
        return this.pdfRemaining;
    }

    public final int component9() {
        return this.batchesUsed;
    }

    public final OcrStatusResponse copy(int i, String str, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23, int i24, int i25, int i26, int i27, int i28, int i29) {
        return new OcrStatusResponse(i, str, i2, i3, i4, i5, i6, i7, i8, i9, i10, i11, i12, i13, i14, i15, i16, i17, i18, i19, i20, i21, i22, i23, i24, i25, i26, i27, i28, i29);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof OcrStatusResponse)) {
            return false;
        }
        OcrStatusResponse ocrStatusResponse = (OcrStatusResponse) obj;
        return this.minVersionCode == ocrStatusResponse.minVersionCode && AbstractC1205eN.n(this.tier, ocrStatusResponse.tier) && this.scanCount == ocrStatusResponse.scanCount && this.scanLimit == ocrStatusResponse.scanLimit && this.scansRemaining == ocrStatusResponse.scansRemaining && this.pdfUsedToday == ocrStatusResponse.pdfUsedToday && this.pdfLimit == ocrStatusResponse.pdfLimit && this.pdfRemaining == ocrStatusResponse.pdfRemaining && this.batchesUsed == ocrStatusResponse.batchesUsed && this.batchTrialLimit == ocrStatusResponse.batchTrialLimit && this.batchesRemaining == ocrStatusResponse.batchesRemaining && this.flipBooksUsed == ocrStatusResponse.flipBooksUsed && this.flipBookTrialLimit == ocrStatusResponse.flipBookTrialLimit && this.flipBooksRemaining == ocrStatusResponse.flipBooksRemaining && this.batchPagesUsed == ocrStatusResponse.batchPagesUsed && this.batchPageLimit == ocrStatusResponse.batchPageLimit && this.batchPagesRemaining == ocrStatusResponse.batchPagesRemaining && this.flipBookPagesUsed == ocrStatusResponse.flipBookPagesUsed && this.flipBookPageLimit == ocrStatusResponse.flipBookPageLimit && this.flipBookPagesRemaining == ocrStatusResponse.flipBookPagesRemaining && this.dailyScansUsed == ocrStatusResponse.dailyScansUsed && this.dailyScanLimit == ocrStatusResponse.dailyScanLimit && this.dailyBatchFolders == ocrStatusResponse.dailyBatchFolders && this.dailyBatchFolderLimit == ocrStatusResponse.dailyBatchFolderLimit && this.dailyBatchPages == ocrStatusResponse.dailyBatchPages && this.dailyBatchPageLimit == ocrStatusResponse.dailyBatchPageLimit && this.dailyFlipBookFolders == ocrStatusResponse.dailyFlipBookFolders && this.dailyFlipBookFolderLimit == ocrStatusResponse.dailyFlipBookFolderLimit && this.dailyFlipBookPages == ocrStatusResponse.dailyFlipBookPages && this.dailyFlipBookPageLimit == ocrStatusResponse.dailyFlipBookPageLimit;
    }

    public final int getBatchPageLimit() {
        return this.batchPageLimit;
    }

    public final int getBatchPagesRemaining() {
        return this.batchPagesRemaining;
    }

    public final int getBatchPagesUsed() {
        return this.batchPagesUsed;
    }

    public final int getBatchTrialLimit() {
        return this.batchTrialLimit;
    }

    public final int getBatchesRemaining() {
        return this.batchesRemaining;
    }

    public final int getBatchesUsed() {
        return this.batchesUsed;
    }

    public final int getDailyBatchFolderLimit() {
        return this.dailyBatchFolderLimit;
    }

    public final int getDailyBatchFolders() {
        return this.dailyBatchFolders;
    }

    public final int getDailyBatchPageLimit() {
        return this.dailyBatchPageLimit;
    }

    public final int getDailyBatchPages() {
        return this.dailyBatchPages;
    }

    public final int getDailyFlipBookFolderLimit() {
        return this.dailyFlipBookFolderLimit;
    }

    public final int getDailyFlipBookFolders() {
        return this.dailyFlipBookFolders;
    }

    public final int getDailyFlipBookPageLimit() {
        return this.dailyFlipBookPageLimit;
    }

    public final int getDailyFlipBookPages() {
        return this.dailyFlipBookPages;
    }

    public final int getDailyScanLimit() {
        return this.dailyScanLimit;
    }

    public final int getDailyScansUsed() {
        return this.dailyScansUsed;
    }

    public final int getFlipBookPageLimit() {
        return this.flipBookPageLimit;
    }

    public final int getFlipBookPagesRemaining() {
        return this.flipBookPagesRemaining;
    }

    public final int getFlipBookPagesUsed() {
        return this.flipBookPagesUsed;
    }

    public final int getFlipBookTrialLimit() {
        return this.flipBookTrialLimit;
    }

    public final int getFlipBooksRemaining() {
        return this.flipBooksRemaining;
    }

    public final int getFlipBooksUsed() {
        return this.flipBooksUsed;
    }

    public final int getMinVersionCode() {
        return this.minVersionCode;
    }

    public final int getPdfLimit() {
        return this.pdfLimit;
    }

    public final int getPdfRemaining() {
        return this.pdfRemaining;
    }

    public final int getPdfUsedToday() {
        return this.pdfUsedToday;
    }

    public final int getScanCount() {
        return this.scanCount;
    }

    public final int getScanLimit() {
        return this.scanLimit;
    }

    public final int getScansRemaining() {
        return this.scansRemaining;
    }

    public final String getTier() {
        return this.tier;
    }

    public int hashCode() {
        return Integer.hashCode(this.dailyFlipBookPageLimit) + SA.q(this.dailyFlipBookPages, SA.q(this.dailyFlipBookFolderLimit, SA.q(this.dailyFlipBookFolders, SA.q(this.dailyBatchPageLimit, SA.q(this.dailyBatchPages, SA.q(this.dailyBatchFolderLimit, SA.q(this.dailyBatchFolders, SA.q(this.dailyScanLimit, SA.q(this.dailyScansUsed, SA.q(this.flipBookPagesRemaining, SA.q(this.flipBookPageLimit, SA.q(this.flipBookPagesUsed, SA.q(this.batchPagesRemaining, SA.q(this.batchPageLimit, SA.q(this.batchPagesUsed, SA.q(this.flipBooksRemaining, SA.q(this.flipBookTrialLimit, SA.q(this.flipBooksUsed, SA.q(this.batchesRemaining, SA.q(this.batchTrialLimit, SA.q(this.batchesUsed, SA.q(this.pdfRemaining, SA.q(this.pdfLimit, SA.q(this.pdfUsedToday, SA.q(this.scansRemaining, SA.q(this.scanLimit, SA.q(this.scanCount, AbstractC1755jn0.b(Integer.hashCode(this.minVersionCode) * 31, 31, this.tier), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31);
    }

    public String toString() {
        return "OcrStatusResponse(minVersionCode=" + this.minVersionCode + ", tier=" + this.tier + ", scanCount=" + this.scanCount + ", scanLimit=" + this.scanLimit + ", scansRemaining=" + this.scansRemaining + ", pdfUsedToday=" + this.pdfUsedToday + ", pdfLimit=" + this.pdfLimit + ", pdfRemaining=" + this.pdfRemaining + ", batchesUsed=" + this.batchesUsed + ", batchTrialLimit=" + this.batchTrialLimit + ", batchesRemaining=" + this.batchesRemaining + ", flipBooksUsed=" + this.flipBooksUsed + ", flipBookTrialLimit=" + this.flipBookTrialLimit + ", flipBooksRemaining=" + this.flipBooksRemaining + ", batchPagesUsed=" + this.batchPagesUsed + ", batchPageLimit=" + this.batchPageLimit + ", batchPagesRemaining=" + this.batchPagesRemaining + ", flipBookPagesUsed=" + this.flipBookPagesUsed + ", flipBookPageLimit=" + this.flipBookPageLimit + ", flipBookPagesRemaining=" + this.flipBookPagesRemaining + ", dailyScansUsed=" + this.dailyScansUsed + ", dailyScanLimit=" + this.dailyScanLimit + ", dailyBatchFolders=" + this.dailyBatchFolders + ", dailyBatchFolderLimit=" + this.dailyBatchFolderLimit + ", dailyBatchPages=" + this.dailyBatchPages + ", dailyBatchPageLimit=" + this.dailyBatchPageLimit + ", dailyFlipBookFolders=" + this.dailyFlipBookFolders + ", dailyFlipBookFolderLimit=" + this.dailyFlipBookFolderLimit + ", dailyFlipBookPages=" + this.dailyFlipBookPages + ", dailyFlipBookPageLimit=" + this.dailyFlipBookPageLimit + ")";
    }

    public OcrStatusResponse(int i, String str, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23, int i24, int i25, int i26, int i27, int i28, int i29) {
        this.minVersionCode = i;
        this.tier = str;
        this.scanCount = i2;
        this.scanLimit = i3;
        this.scansRemaining = i4;
        this.pdfUsedToday = i5;
        this.pdfLimit = i6;
        this.pdfRemaining = i7;
        this.batchesUsed = i8;
        this.batchTrialLimit = i9;
        this.batchesRemaining = i10;
        this.flipBooksUsed = i11;
        this.flipBookTrialLimit = i12;
        this.flipBooksRemaining = i13;
        this.batchPagesUsed = i14;
        this.batchPageLimit = i15;
        this.batchPagesRemaining = i16;
        this.flipBookPagesUsed = i17;
        this.flipBookPageLimit = i18;
        this.flipBookPagesRemaining = i19;
        this.dailyScansUsed = i20;
        this.dailyScanLimit = i21;
        this.dailyBatchFolders = i22;
        this.dailyBatchFolderLimit = i23;
        this.dailyBatchPages = i24;
        this.dailyBatchPageLimit = i25;
        this.dailyFlipBookFolders = i26;
        this.dailyFlipBookFolderLimit = i27;
        this.dailyFlipBookPages = i28;
        this.dailyFlipBookPageLimit = i29;
    }

    public /* synthetic */ OcrStatusResponse(int i, String str, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23, int i24, int i25, int i26, int i27, int i28, int i29, int i30, AbstractC0571Ts abstractC0571Ts) {
        this((i30 & 1) != 0 ? 0 : i, (i30 & 2) != 0 ? "free" : str, (i30 & 4) != 0 ? 0 : i2, (i30 & 8) != 0 ? 5 : i3, (i30 & 16) == 0 ? i4 : 5, (i30 & 32) != 0 ? 0 : i5, (i30 & 64) != 0 ? 1 : i6, (i30 & 128) == 0 ? i7 : 1, (i30 & 256) != 0 ? 0 : i8, (i30 & 512) != 0 ? 3 : i9, (i30 & 1024) != 0 ? 0 : i10, (i30 & 2048) != 0 ? 0 : i11, (i30 & 4096) == 0 ? i12 : 3, (i30 & 8192) != 0 ? 0 : i13, (i30 & 16384) != 0 ? 0 : i14, (i30 & 32768) != 0 ? 60 : i15, (i30 & 65536) != 0 ? 60 : i16, (i30 & 131072) != 0 ? 0 : i17, (i30 & 262144) != 0 ? 60 : i18, (i30 & 524288) == 0 ? i19 : 60, (i30 & 1048576) != 0 ? 0 : i20, (i30 & 2097152) != 0 ? 0 : i21, (i30 & 4194304) != 0 ? 0 : i22, (i30 & 8388608) != 0 ? 0 : i23, (i30 & 16777216) != 0 ? 0 : i24, (i30 & 33554432) != 0 ? 0 : i25, (i30 & 67108864) != 0 ? 0 : i26, (i30 & 134217728) != 0 ? 0 : i27, (i30 & 268435456) != 0 ? 0 : i28, (i30 & 536870912) != 0 ? 0 : i29);
    }
}
