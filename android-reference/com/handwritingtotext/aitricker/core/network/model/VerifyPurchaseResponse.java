package com.handwritingtotext.aitricker.core.network.model;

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
public final class VerifyPurchaseResponse {
    public static final int $stable = 0;

    @InterfaceC2357pi0("success")
    private final boolean success;

    @InterfaceC2357pi0("tier")
    private final String tier;

    public VerifyPurchaseResponse(boolean z, String str) {
        this.success = z;
        this.tier = str;
    }

    public static /* synthetic */ VerifyPurchaseResponse copy$default(VerifyPurchaseResponse verifyPurchaseResponse, boolean z, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            z = verifyPurchaseResponse.success;
        }
        if ((i & 2) != 0) {
            str = verifyPurchaseResponse.tier;
        }
        return verifyPurchaseResponse.copy(z, str);
    }

    public final boolean component1() {
        return this.success;
    }

    public final String component2() {
        return this.tier;
    }

    public final VerifyPurchaseResponse copy(boolean z, String str) {
        return new VerifyPurchaseResponse(z, str);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof VerifyPurchaseResponse)) {
            return false;
        }
        VerifyPurchaseResponse verifyPurchaseResponse = (VerifyPurchaseResponse) obj;
        return this.success == verifyPurchaseResponse.success && AbstractC1205eN.n(this.tier, verifyPurchaseResponse.tier);
    }

    public final boolean getSuccess() {
        return this.success;
    }

    public final String getTier() {
        return this.tier;
    }

    public int hashCode() {
        return this.tier.hashCode() + (Boolean.hashCode(this.success) * 31);
    }

    public String toString() {
        return "VerifyPurchaseResponse(success=" + this.success + ", tier=" + this.tier + ")";
    }
}
