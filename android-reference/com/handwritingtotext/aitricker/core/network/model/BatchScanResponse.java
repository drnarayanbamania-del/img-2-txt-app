package com.handwritingtotext.aitricker.core.network.model;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1205eN;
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
public final class BatchScanResponse {
    public static final int $stable = 8;

    @InterfaceC2357pi0("batchPagesRemaining")
    private final Integer batchPagesRemaining;

    @InterfaceC2357pi0("batchPagesUsed")
    private final Integer batchPagesUsed;

    @InterfaceC2357pi0("batchesRemaining")
    private final Integer batchesRemaining;

    @InterfaceC2357pi0("batchesUsed")
    private final Integer batchesUsed;

    @InterfaceC2357pi0("dailyBatchFolderLimit")
    private final Integer dailyBatchFolderLimit;

    @InterfaceC2357pi0("dailyBatchFolders")
    private final Integer dailyBatchFolders;

    @InterfaceC2357pi0("dailyBatchPageLimit")
    private final Integer dailyBatchPageLimit;

    @InterfaceC2357pi0("dailyBatchPages")
    private final Integer dailyBatchPages;

    @InterfaceC2357pi0("dailyFlipBookFolderLimit")
    private final Integer dailyFlipBookFolderLimit;

    @InterfaceC2357pi0("dailyFlipBookFolders")
    private final Integer dailyFlipBookFolders;

    @InterfaceC2357pi0("dailyFlipBookPageLimit")
    private final Integer dailyFlipBookPageLimit;

    @InterfaceC2357pi0("dailyFlipBookPages")
    private final Integer dailyFlipBookPages;

    @InterfaceC2357pi0("dailyFolderLimit")
    private final Integer dailyFolderLimit;

    @InterfaceC2357pi0("dailyFoldersUsed")
    private final Integer dailyFoldersUsed;

    @InterfaceC2357pi0("error")
    private final String error;

    @InterfaceC2357pi0("flipBookPagesRemaining")
    private final Integer flipBookPagesRemaining;

    @InterfaceC2357pi0("flipBookPagesUsed")
    private final Integer flipBookPagesUsed;

    @InterfaceC2357pi0("flipBookTrialLimit")
    private final Integer flipBookTrialLimit;

    @InterfaceC2357pi0("flipBooksRemaining")
    private final Integer flipBooksRemaining;

    @InterfaceC2357pi0("flipBooksUsed")
    private final Integer flipBooksUsed;

    @InterfaceC2357pi0("maxPages")
    private final Integer maxPages;

    @InterfaceC2357pi0("message")
    private final String message;

    @InterfaceC2357pi0("pageLimit")
    private final Integer pageLimit;

    @InterfaceC2357pi0("pages")
    private final List<BatchPageResult> pages;

    @InterfaceC2357pi0("pagesRemaining")
    private final Integer pagesRemaining;

    @InterfaceC2357pi0("pagesUsed")
    private final Integer pagesUsed;

    @InterfaceC2357pi0("pool")
    private final String pool;

    @InterfaceC2357pi0("success")
    private final boolean success;

    @InterfaceC2357pi0("tier")
    private final String tier;

    public BatchScanResponse(boolean z, String str, String str2, List<BatchPageResult> list, String str3, Integer num, Integer num2, Integer num3, String str4, Integer num4, Integer num5, Integer num6, Integer num7, Integer num8, Integer num9, Integer num10, Integer num11, Integer num12, Integer num13, Integer num14, Integer num15, Integer num16, Integer num17, Integer num18, Integer num19, Integer num20, Integer num21, Integer num22, Integer num23) {
        this.success = z;
        this.error = str;
        this.message = str2;
        this.pages = list;
        this.tier = str3;
        this.batchesUsed = num;
        this.batchesRemaining = num2;
        this.maxPages = num3;
        this.pool = str4;
        this.batchPagesUsed = num4;
        this.batchPagesRemaining = num5;
        this.flipBookPagesUsed = num6;
        this.flipBookPagesRemaining = num7;
        this.flipBooksUsed = num8;
        this.flipBookTrialLimit = num9;
        this.flipBooksRemaining = num10;
        this.dailyBatchFolders = num11;
        this.dailyBatchFolderLimit = num12;
        this.dailyBatchPages = num13;
        this.dailyBatchPageLimit = num14;
        this.dailyFlipBookFolders = num15;
        this.dailyFlipBookFolderLimit = num16;
        this.dailyFlipBookPages = num17;
        this.dailyFlipBookPageLimit = num18;
        this.dailyFoldersUsed = num19;
        this.dailyFolderLimit = num20;
        this.pagesUsed = num21;
        this.pageLimit = num22;
        this.pagesRemaining = num23;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ BatchScanResponse copy$default(BatchScanResponse batchScanResponse, boolean z, String str, String str2, List list, String str3, Integer num, Integer num2, Integer num3, String str4, Integer num4, Integer num5, Integer num6, Integer num7, Integer num8, Integer num9, Integer num10, Integer num11, Integer num12, Integer num13, Integer num14, Integer num15, Integer num16, Integer num17, Integer num18, Integer num19, Integer num20, Integer num21, Integer num22, Integer num23, int i, Object obj) {
        Integer num24;
        Integer num25;
        boolean z2 = (i & 1) != 0 ? batchScanResponse.success : z;
        String str5 = (i & 2) != 0 ? batchScanResponse.error : str;
        String str6 = (i & 4) != 0 ? batchScanResponse.message : str2;
        List list2 = (i & 8) != 0 ? batchScanResponse.pages : list;
        String str7 = (i & 16) != 0 ? batchScanResponse.tier : str3;
        Integer num26 = (i & 32) != 0 ? batchScanResponse.batchesUsed : num;
        Integer num27 = (i & 64) != 0 ? batchScanResponse.batchesRemaining : num2;
        Integer num28 = (i & 128) != 0 ? batchScanResponse.maxPages : num3;
        String str8 = (i & 256) != 0 ? batchScanResponse.pool : str4;
        Integer num29 = (i & 512) != 0 ? batchScanResponse.batchPagesUsed : num4;
        Integer num30 = (i & 1024) != 0 ? batchScanResponse.batchPagesRemaining : num5;
        Integer num31 = (i & 2048) != 0 ? batchScanResponse.flipBookPagesUsed : num6;
        Integer num32 = (i & 4096) != 0 ? batchScanResponse.flipBookPagesRemaining : num7;
        Integer num33 = (i & 8192) != 0 ? batchScanResponse.flipBooksUsed : num8;
        boolean z3 = z2;
        Integer num34 = (i & 16384) != 0 ? batchScanResponse.flipBookTrialLimit : num9;
        Integer num35 = (i & 32768) != 0 ? batchScanResponse.flipBooksRemaining : num10;
        Integer num36 = (i & 65536) != 0 ? batchScanResponse.dailyBatchFolders : num11;
        Integer num37 = (i & 131072) != 0 ? batchScanResponse.dailyBatchFolderLimit : num12;
        Integer num38 = (i & 262144) != 0 ? batchScanResponse.dailyBatchPages : num13;
        Integer num39 = (i & 524288) != 0 ? batchScanResponse.dailyBatchPageLimit : num14;
        Integer num40 = (i & 1048576) != 0 ? batchScanResponse.dailyFlipBookFolders : num15;
        Integer num41 = (i & 2097152) != 0 ? batchScanResponse.dailyFlipBookFolderLimit : num16;
        Integer num42 = (i & 4194304) != 0 ? batchScanResponse.dailyFlipBookPages : num17;
        Integer num43 = (i & 8388608) != 0 ? batchScanResponse.dailyFlipBookPageLimit : num18;
        Integer num44 = (i & 16777216) != 0 ? batchScanResponse.dailyFoldersUsed : num19;
        Integer num45 = (i & 33554432) != 0 ? batchScanResponse.dailyFolderLimit : num20;
        Integer num46 = (i & 67108864) != 0 ? batchScanResponse.pagesUsed : num21;
        Integer num47 = (i & 134217728) != 0 ? batchScanResponse.pageLimit : num22;
        if ((i & 268435456) != 0) {
            num25 = num47;
            num24 = batchScanResponse.pagesRemaining;
        } else {
            num24 = num23;
            num25 = num47;
        }
        return batchScanResponse.copy(z3, str5, str6, list2, str7, num26, num27, num28, str8, num29, num30, num31, num32, num33, num34, num35, num36, num37, num38, num39, num40, num41, num42, num43, num44, num45, num46, num25, num24);
    }

    public final boolean component1() {
        return this.success;
    }

    public final Integer component10() {
        return this.batchPagesUsed;
    }

    public final Integer component11() {
        return this.batchPagesRemaining;
    }

    public final Integer component12() {
        return this.flipBookPagesUsed;
    }

    public final Integer component13() {
        return this.flipBookPagesRemaining;
    }

    public final Integer component14() {
        return this.flipBooksUsed;
    }

    public final Integer component15() {
        return this.flipBookTrialLimit;
    }

    public final Integer component16() {
        return this.flipBooksRemaining;
    }

    public final Integer component17() {
        return this.dailyBatchFolders;
    }

    public final Integer component18() {
        return this.dailyBatchFolderLimit;
    }

    public final Integer component19() {
        return this.dailyBatchPages;
    }

    public final String component2() {
        return this.error;
    }

    public final Integer component20() {
        return this.dailyBatchPageLimit;
    }

    public final Integer component21() {
        return this.dailyFlipBookFolders;
    }

    public final Integer component22() {
        return this.dailyFlipBookFolderLimit;
    }

    public final Integer component23() {
        return this.dailyFlipBookPages;
    }

    public final Integer component24() {
        return this.dailyFlipBookPageLimit;
    }

    public final Integer component25() {
        return this.dailyFoldersUsed;
    }

    public final Integer component26() {
        return this.dailyFolderLimit;
    }

    public final Integer component27() {
        return this.pagesUsed;
    }

    public final Integer component28() {
        return this.pageLimit;
    }

    public final Integer component29() {
        return this.pagesRemaining;
    }

    public final String component3() {
        return this.message;
    }

    public final List<BatchPageResult> component4() {
        return this.pages;
    }

    public final String component5() {
        return this.tier;
    }

    public final Integer component6() {
        return this.batchesUsed;
    }

    public final Integer component7() {
        return this.batchesRemaining;
    }

    public final Integer component8() {
        return this.maxPages;
    }

    public final String component9() {
        return this.pool;
    }

    public final BatchScanResponse copy(boolean z, String str, String str2, List<BatchPageResult> list, String str3, Integer num, Integer num2, Integer num3, String str4, Integer num4, Integer num5, Integer num6, Integer num7, Integer num8, Integer num9, Integer num10, Integer num11, Integer num12, Integer num13, Integer num14, Integer num15, Integer num16, Integer num17, Integer num18, Integer num19, Integer num20, Integer num21, Integer num22, Integer num23) {
        return new BatchScanResponse(z, str, str2, list, str3, num, num2, num3, str4, num4, num5, num6, num7, num8, num9, num10, num11, num12, num13, num14, num15, num16, num17, num18, num19, num20, num21, num22, num23);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BatchScanResponse)) {
            return false;
        }
        BatchScanResponse batchScanResponse = (BatchScanResponse) obj;
        return this.success == batchScanResponse.success && AbstractC1205eN.n(this.error, batchScanResponse.error) && AbstractC1205eN.n(this.message, batchScanResponse.message) && AbstractC1205eN.n(this.pages, batchScanResponse.pages) && AbstractC1205eN.n(this.tier, batchScanResponse.tier) && AbstractC1205eN.n(this.batchesUsed, batchScanResponse.batchesUsed) && AbstractC1205eN.n(this.batchesRemaining, batchScanResponse.batchesRemaining) && AbstractC1205eN.n(this.maxPages, batchScanResponse.maxPages) && AbstractC1205eN.n(this.pool, batchScanResponse.pool) && AbstractC1205eN.n(this.batchPagesUsed, batchScanResponse.batchPagesUsed) && AbstractC1205eN.n(this.batchPagesRemaining, batchScanResponse.batchPagesRemaining) && AbstractC1205eN.n(this.flipBookPagesUsed, batchScanResponse.flipBookPagesUsed) && AbstractC1205eN.n(this.flipBookPagesRemaining, batchScanResponse.flipBookPagesRemaining) && AbstractC1205eN.n(this.flipBooksUsed, batchScanResponse.flipBooksUsed) && AbstractC1205eN.n(this.flipBookTrialLimit, batchScanResponse.flipBookTrialLimit) && AbstractC1205eN.n(this.flipBooksRemaining, batchScanResponse.flipBooksRemaining) && AbstractC1205eN.n(this.dailyBatchFolders, batchScanResponse.dailyBatchFolders) && AbstractC1205eN.n(this.dailyBatchFolderLimit, batchScanResponse.dailyBatchFolderLimit) && AbstractC1205eN.n(this.dailyBatchPages, batchScanResponse.dailyBatchPages) && AbstractC1205eN.n(this.dailyBatchPageLimit, batchScanResponse.dailyBatchPageLimit) && AbstractC1205eN.n(this.dailyFlipBookFolders, batchScanResponse.dailyFlipBookFolders) && AbstractC1205eN.n(this.dailyFlipBookFolderLimit, batchScanResponse.dailyFlipBookFolderLimit) && AbstractC1205eN.n(this.dailyFlipBookPages, batchScanResponse.dailyFlipBookPages) && AbstractC1205eN.n(this.dailyFlipBookPageLimit, batchScanResponse.dailyFlipBookPageLimit) && AbstractC1205eN.n(this.dailyFoldersUsed, batchScanResponse.dailyFoldersUsed) && AbstractC1205eN.n(this.dailyFolderLimit, batchScanResponse.dailyFolderLimit) && AbstractC1205eN.n(this.pagesUsed, batchScanResponse.pagesUsed) && AbstractC1205eN.n(this.pageLimit, batchScanResponse.pageLimit) && AbstractC1205eN.n(this.pagesRemaining, batchScanResponse.pagesRemaining);
    }

    public final Integer getBatchPagesRemaining() {
        return this.batchPagesRemaining;
    }

    public final Integer getBatchPagesUsed() {
        return this.batchPagesUsed;
    }

    public final Integer getBatchesRemaining() {
        return this.batchesRemaining;
    }

    public final Integer getBatchesUsed() {
        return this.batchesUsed;
    }

    public final Integer getDailyBatchFolderLimit() {
        return this.dailyBatchFolderLimit;
    }

    public final Integer getDailyBatchFolders() {
        return this.dailyBatchFolders;
    }

    public final Integer getDailyBatchPageLimit() {
        return this.dailyBatchPageLimit;
    }

    public final Integer getDailyBatchPages() {
        return this.dailyBatchPages;
    }

    public final Integer getDailyFlipBookFolderLimit() {
        return this.dailyFlipBookFolderLimit;
    }

    public final Integer getDailyFlipBookFolders() {
        return this.dailyFlipBookFolders;
    }

    public final Integer getDailyFlipBookPageLimit() {
        return this.dailyFlipBookPageLimit;
    }

    public final Integer getDailyFlipBookPages() {
        return this.dailyFlipBookPages;
    }

    public final Integer getDailyFolderLimit() {
        return this.dailyFolderLimit;
    }

    public final Integer getDailyFoldersUsed() {
        return this.dailyFoldersUsed;
    }

    public final String getError() {
        return this.error;
    }

    public final Integer getFlipBookPagesRemaining() {
        return this.flipBookPagesRemaining;
    }

    public final Integer getFlipBookPagesUsed() {
        return this.flipBookPagesUsed;
    }

    public final Integer getFlipBookTrialLimit() {
        return this.flipBookTrialLimit;
    }

    public final Integer getFlipBooksRemaining() {
        return this.flipBooksRemaining;
    }

    public final Integer getFlipBooksUsed() {
        return this.flipBooksUsed;
    }

    public final Integer getMaxPages() {
        return this.maxPages;
    }

    public final String getMessage() {
        return this.message;
    }

    public final Integer getPageLimit() {
        return this.pageLimit;
    }

    public final List<BatchPageResult> getPages() {
        return this.pages;
    }

    public final Integer getPagesRemaining() {
        return this.pagesRemaining;
    }

    public final Integer getPagesUsed() {
        return this.pagesUsed;
    }

    public final String getPool() {
        return this.pool;
    }

    public final boolean getSuccess() {
        return this.success;
    }

    public final String getTier() {
        return this.tier;
    }

    public int hashCode() {
        int iHashCode = Boolean.hashCode(this.success) * 31;
        String str = this.error;
        int iHashCode2 = (iHashCode + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.message;
        int iHashCode3 = (iHashCode2 + (str2 == null ? 0 : str2.hashCode())) * 31;
        List<BatchPageResult> list = this.pages;
        int iHashCode4 = (iHashCode3 + (list == null ? 0 : list.hashCode())) * 31;
        String str3 = this.tier;
        int iHashCode5 = (iHashCode4 + (str3 == null ? 0 : str3.hashCode())) * 31;
        Integer num = this.batchesUsed;
        int iHashCode6 = (iHashCode5 + (num == null ? 0 : num.hashCode())) * 31;
        Integer num2 = this.batchesRemaining;
        int iHashCode7 = (iHashCode6 + (num2 == null ? 0 : num2.hashCode())) * 31;
        Integer num3 = this.maxPages;
        int iHashCode8 = (iHashCode7 + (num3 == null ? 0 : num3.hashCode())) * 31;
        String str4 = this.pool;
        int iHashCode9 = (iHashCode8 + (str4 == null ? 0 : str4.hashCode())) * 31;
        Integer num4 = this.batchPagesUsed;
        int iHashCode10 = (iHashCode9 + (num4 == null ? 0 : num4.hashCode())) * 31;
        Integer num5 = this.batchPagesRemaining;
        int iHashCode11 = (iHashCode10 + (num5 == null ? 0 : num5.hashCode())) * 31;
        Integer num6 = this.flipBookPagesUsed;
        int iHashCode12 = (iHashCode11 + (num6 == null ? 0 : num6.hashCode())) * 31;
        Integer num7 = this.flipBookPagesRemaining;
        int iHashCode13 = (iHashCode12 + (num7 == null ? 0 : num7.hashCode())) * 31;
        Integer num8 = this.flipBooksUsed;
        int iHashCode14 = (iHashCode13 + (num8 == null ? 0 : num8.hashCode())) * 31;
        Integer num9 = this.flipBookTrialLimit;
        int iHashCode15 = (iHashCode14 + (num9 == null ? 0 : num9.hashCode())) * 31;
        Integer num10 = this.flipBooksRemaining;
        int iHashCode16 = (iHashCode15 + (num10 == null ? 0 : num10.hashCode())) * 31;
        Integer num11 = this.dailyBatchFolders;
        int iHashCode17 = (iHashCode16 + (num11 == null ? 0 : num11.hashCode())) * 31;
        Integer num12 = this.dailyBatchFolderLimit;
        int iHashCode18 = (iHashCode17 + (num12 == null ? 0 : num12.hashCode())) * 31;
        Integer num13 = this.dailyBatchPages;
        int iHashCode19 = (iHashCode18 + (num13 == null ? 0 : num13.hashCode())) * 31;
        Integer num14 = this.dailyBatchPageLimit;
        int iHashCode20 = (iHashCode19 + (num14 == null ? 0 : num14.hashCode())) * 31;
        Integer num15 = this.dailyFlipBookFolders;
        int iHashCode21 = (iHashCode20 + (num15 == null ? 0 : num15.hashCode())) * 31;
        Integer num16 = this.dailyFlipBookFolderLimit;
        int iHashCode22 = (iHashCode21 + (num16 == null ? 0 : num16.hashCode())) * 31;
        Integer num17 = this.dailyFlipBookPages;
        int iHashCode23 = (iHashCode22 + (num17 == null ? 0 : num17.hashCode())) * 31;
        Integer num18 = this.dailyFlipBookPageLimit;
        int iHashCode24 = (iHashCode23 + (num18 == null ? 0 : num18.hashCode())) * 31;
        Integer num19 = this.dailyFoldersUsed;
        int iHashCode25 = (iHashCode24 + (num19 == null ? 0 : num19.hashCode())) * 31;
        Integer num20 = this.dailyFolderLimit;
        int iHashCode26 = (iHashCode25 + (num20 == null ? 0 : num20.hashCode())) * 31;
        Integer num21 = this.pagesUsed;
        int iHashCode27 = (iHashCode26 + (num21 == null ? 0 : num21.hashCode())) * 31;
        Integer num22 = this.pageLimit;
        int iHashCode28 = (iHashCode27 + (num22 == null ? 0 : num22.hashCode())) * 31;
        Integer num23 = this.pagesRemaining;
        return iHashCode28 + (num23 != null ? num23.hashCode() : 0);
    }

    public String toString() {
        return "BatchScanResponse(success=" + this.success + ", error=" + this.error + ", message=" + this.message + ", pages=" + this.pages + ", tier=" + this.tier + ", batchesUsed=" + this.batchesUsed + ", batchesRemaining=" + this.batchesRemaining + ", maxPages=" + this.maxPages + ", pool=" + this.pool + ", batchPagesUsed=" + this.batchPagesUsed + ", batchPagesRemaining=" + this.batchPagesRemaining + ", flipBookPagesUsed=" + this.flipBookPagesUsed + ", flipBookPagesRemaining=" + this.flipBookPagesRemaining + ", flipBooksUsed=" + this.flipBooksUsed + ", flipBookTrialLimit=" + this.flipBookTrialLimit + ", flipBooksRemaining=" + this.flipBooksRemaining + ", dailyBatchFolders=" + this.dailyBatchFolders + ", dailyBatchFolderLimit=" + this.dailyBatchFolderLimit + ", dailyBatchPages=" + this.dailyBatchPages + ", dailyBatchPageLimit=" + this.dailyBatchPageLimit + ", dailyFlipBookFolders=" + this.dailyFlipBookFolders + ", dailyFlipBookFolderLimit=" + this.dailyFlipBookFolderLimit + ", dailyFlipBookPages=" + this.dailyFlipBookPages + ", dailyFlipBookPageLimit=" + this.dailyFlipBookPageLimit + ", dailyFoldersUsed=" + this.dailyFoldersUsed + ", dailyFolderLimit=" + this.dailyFolderLimit + ", pagesUsed=" + this.pagesUsed + ", pageLimit=" + this.pageLimit + ", pagesRemaining=" + this.pagesRemaining + ")";
    }

    public /* synthetic */ BatchScanResponse(boolean z, String str, String str2, List list, String str3, Integer num, Integer num2, Integer num3, String str4, Integer num4, Integer num5, Integer num6, Integer num7, Integer num8, Integer num9, Integer num10, Integer num11, Integer num12, Integer num13, Integer num14, Integer num15, Integer num16, Integer num17, Integer num18, Integer num19, Integer num20, Integer num21, Integer num22, Integer num23, int i, AbstractC0571Ts abstractC0571Ts) {
        this(z, (i & 2) != 0 ? null : str, (i & 4) != 0 ? null : str2, (i & 8) != 0 ? null : list, (i & 16) != 0 ? null : str3, (i & 32) != 0 ? null : num, (i & 64) != 0 ? null : num2, (i & 128) != 0 ? null : num3, (i & 256) != 0 ? null : str4, (i & 512) != 0 ? null : num4, (i & 1024) != 0 ? null : num5, (i & 2048) != 0 ? null : num6, (i & 4096) != 0 ? null : num7, (i & 8192) != 0 ? null : num8, (i & 16384) != 0 ? null : num9, (i & 32768) != 0 ? null : num10, (i & 65536) != 0 ? null : num11, (i & 131072) != 0 ? null : num12, (i & 262144) != 0 ? null : num13, (i & 524288) != 0 ? null : num14, (i & 1048576) != 0 ? null : num15, (i & 2097152) != 0 ? null : num16, (i & 4194304) != 0 ? null : num17, (i & 8388608) != 0 ? null : num18, (i & 16777216) != 0 ? null : num19, (i & 33554432) != 0 ? null : num20, (i & 67108864) != 0 ? null : num21, (i & 134217728) != 0 ? null : num22, (i & 268435456) != 0 ? null : num23);
    }
}
