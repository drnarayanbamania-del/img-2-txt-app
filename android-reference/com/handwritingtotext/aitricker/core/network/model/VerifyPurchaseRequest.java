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
public final class VerifyPurchaseRequest {
    public static final int $stable = 0;

    @InterfaceC2357pi0("deviceId")
    private final String deviceId;

    @InterfaceC2357pi0("productId")
    private final String productId;

    @InterfaceC2357pi0("purchaseToken")
    private final String purchaseToken;

    public VerifyPurchaseRequest(String str, String str2, String str3) {
        this.deviceId = str;
        this.purchaseToken = str2;
        this.productId = str3;
    }

    public static /* synthetic */ VerifyPurchaseRequest copy$default(VerifyPurchaseRequest verifyPurchaseRequest, String str, String str2, String str3, int i, Object obj) {
        if ((i & 1) != 0) {
            str = verifyPurchaseRequest.deviceId;
        }
        if ((i & 2) != 0) {
            str2 = verifyPurchaseRequest.purchaseToken;
        }
        if ((i & 4) != 0) {
            str3 = verifyPurchaseRequest.productId;
        }
        return verifyPurchaseRequest.copy(str, str2, str3);
    }

    public final String component1() {
        return this.deviceId;
    }

    public final String component2() {
        return this.purchaseToken;
    }

    public final String component3() {
        return this.productId;
    }

    public final VerifyPurchaseRequest copy(String str, String str2, String str3) {
        return new VerifyPurchaseRequest(str, str2, str3);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof VerifyPurchaseRequest)) {
            return false;
        }
        VerifyPurchaseRequest verifyPurchaseRequest = (VerifyPurchaseRequest) obj;
        return AbstractC1205eN.n(this.deviceId, verifyPurchaseRequest.deviceId) && AbstractC1205eN.n(this.purchaseToken, verifyPurchaseRequest.purchaseToken) && AbstractC1205eN.n(this.productId, verifyPurchaseRequest.productId);
    }

    public final String getDeviceId() {
        return this.deviceId;
    }

    public final String getProductId() {
        return this.productId;
    }

    public final String getPurchaseToken() {
        return this.purchaseToken;
    }

    public int hashCode() {
        return this.productId.hashCode() + AbstractC1755jn0.b(this.deviceId.hashCode() * 31, 31, this.purchaseToken);
    }

    public String toString() {
        String str = this.deviceId;
        String str2 = this.purchaseToken;
        return AbstractC1742jh.n(AbstractC1742jh.p("VerifyPurchaseRequest(deviceId=", str, ", purchaseToken=", str2, ", productId="), this.productId, ")");
    }
}
