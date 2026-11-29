package com.handwritingtotext.aitricker.core.network.model;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1205eN;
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
public final class BatchPageResult {
    public static final int $stable = 0;

    @InterfaceC2357pi0("error")
    private final String error;

    @InterfaceC2357pi0("pageIndex")
    private final int pageIndex;

    @InterfaceC2357pi0("success")
    private final boolean success;

    @InterfaceC2357pi0("text")
    private final String text;

    public BatchPageResult(int i, boolean z, String str, String str2) {
        this.pageIndex = i;
        this.success = z;
        this.text = str;
        this.error = str2;
    }

    public static /* synthetic */ BatchPageResult copy$default(BatchPageResult batchPageResult, int i, boolean z, String str, String str2, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = batchPageResult.pageIndex;
        }
        if ((i2 & 2) != 0) {
            z = batchPageResult.success;
        }
        if ((i2 & 4) != 0) {
            str = batchPageResult.text;
        }
        if ((i2 & 8) != 0) {
            str2 = batchPageResult.error;
        }
        return batchPageResult.copy(i, z, str, str2);
    }

    public final int component1() {
        return this.pageIndex;
    }

    public final boolean component2() {
        return this.success;
    }

    public final String component3() {
        return this.text;
    }

    public final String component4() {
        return this.error;
    }

    public final BatchPageResult copy(int i, boolean z, String str, String str2) {
        return new BatchPageResult(i, z, str, str2);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BatchPageResult)) {
            return false;
        }
        BatchPageResult batchPageResult = (BatchPageResult) obj;
        return this.pageIndex == batchPageResult.pageIndex && this.success == batchPageResult.success && AbstractC1205eN.n(this.text, batchPageResult.text) && AbstractC1205eN.n(this.error, batchPageResult.error);
    }

    public final String getError() {
        return this.error;
    }

    public final int getPageIndex() {
        return this.pageIndex;
    }

    public final boolean getSuccess() {
        return this.success;
    }

    public final String getText() {
        return this.text;
    }

    public int hashCode() {
        int iC = AbstractC1755jn0.c(Integer.hashCode(this.pageIndex) * 31, 31, this.success);
        String str = this.text;
        int iHashCode = (iC + (str == null ? 0 : str.hashCode())) * 31;
        String str2 = this.error;
        return iHashCode + (str2 != null ? str2.hashCode() : 0);
    }

    public String toString() {
        return "BatchPageResult(pageIndex=" + this.pageIndex + ", success=" + this.success + ", text=" + this.text + ", error=" + this.error + ")";
    }

    public /* synthetic */ BatchPageResult(int i, boolean z, String str, String str2, int i2, AbstractC0571Ts abstractC0571Ts) {
        this(i, z, str, (i2 & 8) != 0 ? null : str2);
    }
}
