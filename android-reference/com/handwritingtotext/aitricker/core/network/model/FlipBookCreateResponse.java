package com.handwritingtotext.aitricker.core.network.model;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1205eN;
import defpackage.AbstractC1742jh;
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
public final class FlipBookCreateResponse {
    public static final int $stable = 0;

    @InterfaceC2357pi0("alreadyBuilt")
    private final boolean alreadyBuilt;

    @InterfaceC2357pi0("dailyFlipBookFolderLimit")
    private final Integer dailyFlipBookFolderLimit;

    @InterfaceC2357pi0("dailyFlipBookFolders")
    private final Integer dailyFlipBookFolders;

    @InterfaceC2357pi0("error")
    private final String error;

    @InterfaceC2357pi0("flipBookTrialLimit")
    private final int flipBookTrialLimit;

    @InterfaceC2357pi0("flipBooksRemaining")
    private final int flipBooksRemaining;

    @InterfaceC2357pi0("flipBooksUsed")
    private final int flipBooksUsed;

    @InterfaceC2357pi0("message")
    private final String message;

    @InterfaceC2357pi0("success")
    private final boolean success;

    @InterfaceC2357pi0("tier")
    private final String tier;

    public FlipBookCreateResponse() {
        this(false, null, null, false, null, 0, 0, 0, null, null, 1023, null);
    }

    public static /* synthetic */ FlipBookCreateResponse copy$default(FlipBookCreateResponse flipBookCreateResponse, boolean z, String str, String str2, boolean z2, String str3, int i, int i2, int i3, Integer num, Integer num2, int i4, Object obj) {
        if ((i4 & 1) != 0) {
            z = flipBookCreateResponse.success;
        }
        if ((i4 & 2) != 0) {
            str = flipBookCreateResponse.error;
        }
        if ((i4 & 4) != 0) {
            str2 = flipBookCreateResponse.message;
        }
        if ((i4 & 8) != 0) {
            z2 = flipBookCreateResponse.alreadyBuilt;
        }
        if ((i4 & 16) != 0) {
            str3 = flipBookCreateResponse.tier;
        }
        if ((i4 & 32) != 0) {
            i = flipBookCreateResponse.flipBooksUsed;
        }
        if ((i4 & 64) != 0) {
            i2 = flipBookCreateResponse.flipBookTrialLimit;
        }
        if ((i4 & 128) != 0) {
            i3 = flipBookCreateResponse.flipBooksRemaining;
        }
        if ((i4 & 256) != 0) {
            num = flipBookCreateResponse.dailyFlipBookFolders;
        }
        if ((i4 & 512) != 0) {
            num2 = flipBookCreateResponse.dailyFlipBookFolderLimit;
        }
        Integer num3 = num;
        Integer num4 = num2;
        int i5 = i2;
        int i6 = i3;
        String str4 = str3;
        int i7 = i;
        return flipBookCreateResponse.copy(z, str, str2, z2, str4, i7, i5, i6, num3, num4);
    }

    public final boolean component1() {
        return this.success;
    }

    public final Integer component10() {
        return this.dailyFlipBookFolderLimit;
    }

    public final String component2() {
        return this.error;
    }

    public final String component3() {
        return this.message;
    }

    public final boolean component4() {
        return this.alreadyBuilt;
    }

    public final String component5() {
        return this.tier;
    }

    public final int component6() {
        return this.flipBooksUsed;
    }

    public final int component7() {
        return this.flipBookTrialLimit;
    }

    public final int component8() {
        return this.flipBooksRemaining;
    }

    public final Integer component9() {
        return this.dailyFlipBookFolders;
    }

    public final FlipBookCreateResponse copy(boolean z, String str, String str2, boolean z2, String str3, int i, int i2, int i3, Integer num, Integer num2) {
        return new FlipBookCreateResponse(z, str, str2, z2, str3, i, i2, i3, num, num2);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FlipBookCreateResponse)) {
            return false;
        }
        FlipBookCreateResponse flipBookCreateResponse = (FlipBookCreateResponse) obj;
        return this.success == flipBookCreateResponse.success && AbstractC1205eN.n(this.error, flipBookCreateResponse.error) && AbstractC1205eN.n(this.message, flipBookCreateResponse.message) && this.alreadyBuilt == flipBookCreateResponse.alreadyBuilt && AbstractC1205eN.n(this.tier, flipBookCreateResponse.tier) && this.flipBooksUsed == flipBookCreateResponse.flipBooksUsed && this.flipBookTrialLimit == flipBookCreateResponse.flipBookTrialLimit && this.flipBooksRemaining == flipBookCreateResponse.flipBooksRemaining && AbstractC1205eN.n(this.dailyFlipBookFolders, flipBookCreateResponse.dailyFlipBookFolders) && AbstractC1205eN.n(this.dailyFlipBookFolderLimit, flipBookCreateResponse.dailyFlipBookFolderLimit);
    }

    public final boolean getAlreadyBuilt() {
        return this.alreadyBuilt;
    }

    public final Integer getDailyFlipBookFolderLimit() {
        return this.dailyFlipBookFolderLimit;
    }

    public final Integer getDailyFlipBookFolders() {
        return this.dailyFlipBookFolders;
    }

    public final String getError() {
        return this.error;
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

    public final String getMessage() {
        return this.message;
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
        int iQ = SA.q(this.flipBooksRemaining, SA.q(this.flipBookTrialLimit, SA.q(this.flipBooksUsed, AbstractC1755jn0.b(AbstractC1755jn0.c((iHashCode2 + (str2 == null ? 0 : str2.hashCode())) * 31, 31, this.alreadyBuilt), 31, this.tier), 31), 31), 31);
        Integer num = this.dailyFlipBookFolders;
        int iHashCode3 = (iQ + (num == null ? 0 : num.hashCode())) * 31;
        Integer num2 = this.dailyFlipBookFolderLimit;
        return iHashCode3 + (num2 != null ? num2.hashCode() : 0);
    }

    public String toString() {
        boolean z = this.success;
        String str = this.error;
        String str2 = this.message;
        boolean z2 = this.alreadyBuilt;
        String str3 = this.tier;
        int i = this.flipBooksUsed;
        int i2 = this.flipBookTrialLimit;
        int i3 = this.flipBooksRemaining;
        Integer num = this.dailyFlipBookFolders;
        Integer num2 = this.dailyFlipBookFolderLimit;
        StringBuilder sb = new StringBuilder("FlipBookCreateResponse(success=");
        sb.append(z);
        sb.append(", error=");
        sb.append(str);
        sb.append(", message=");
        sb.append(str2);
        sb.append(", alreadyBuilt=");
        sb.append(z2);
        sb.append(", tier=");
        AbstractC1742jh.u(sb, str3, ", flipBooksUsed=", i, ", flipBookTrialLimit=");
        sb.append(i2);
        sb.append(", flipBooksRemaining=");
        sb.append(i3);
        sb.append(", dailyFlipBookFolders=");
        sb.append(num);
        sb.append(", dailyFlipBookFolderLimit=");
        sb.append(num2);
        sb.append(")");
        return sb.toString();
    }

    public FlipBookCreateResponse(boolean z, String str, String str2, boolean z2, String str3, int i, int i2, int i3, Integer num, Integer num2) {
        this.success = z;
        this.error = str;
        this.message = str2;
        this.alreadyBuilt = z2;
        this.tier = str3;
        this.flipBooksUsed = i;
        this.flipBookTrialLimit = i2;
        this.flipBooksRemaining = i3;
        this.dailyFlipBookFolders = num;
        this.dailyFlipBookFolderLimit = num2;
    }

    public /* synthetic */ FlipBookCreateResponse(boolean z, String str, String str2, boolean z2, String str3, int i, int i2, int i3, Integer num, Integer num2, int i4, AbstractC0571Ts abstractC0571Ts) {
        this((i4 & 1) != 0 ? false : z, (i4 & 2) != 0 ? null : str, (i4 & 4) != 0 ? null : str2, (i4 & 8) != 0 ? false : z2, (i4 & 16) != 0 ? "free" : str3, (i4 & 32) != 0 ? 0 : i, (i4 & 64) != 0 ? 3 : i2, (i4 & 128) != 0 ? 0 : i3, (i4 & 256) != 0 ? null : num, (i4 & 512) != 0 ? null : num2);
    }
}
