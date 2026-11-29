package com.handwritingtotext.aitricker.data.db;

import defpackage.AbstractC1205eN;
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
public final class FolderSummary {
    public static final int $stable = 0;
    private final long folderId;
    private final int pageCount;
    private final String previewImageUri;
    private final int wordCount;

    public FolderSummary(long j, int i, int i2, String str) {
        this.folderId = j;
        this.pageCount = i;
        this.wordCount = i2;
        this.previewImageUri = str;
    }

    public static /* synthetic */ FolderSummary copy$default(FolderSummary folderSummary, long j, int i, int i2, String str, int i3, Object obj) {
        if ((i3 & 1) != 0) {
            j = folderSummary.folderId;
        }
        long j2 = j;
        if ((i3 & 2) != 0) {
            i = folderSummary.pageCount;
        }
        int i4 = i;
        if ((i3 & 4) != 0) {
            i2 = folderSummary.wordCount;
        }
        int i5 = i2;
        if ((i3 & 8) != 0) {
            str = folderSummary.previewImageUri;
        }
        return folderSummary.copy(j2, i4, i5, str);
    }

    public final long component1() {
        return this.folderId;
    }

    public final int component2() {
        return this.pageCount;
    }

    public final int component3() {
        return this.wordCount;
    }

    public final String component4() {
        return this.previewImageUri;
    }

    public final FolderSummary copy(long j, int i, int i2, String str) {
        return new FolderSummary(j, i, i2, str);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FolderSummary)) {
            return false;
        }
        FolderSummary folderSummary = (FolderSummary) obj;
        return this.folderId == folderSummary.folderId && this.pageCount == folderSummary.pageCount && this.wordCount == folderSummary.wordCount && AbstractC1205eN.n(this.previewImageUri, folderSummary.previewImageUri);
    }

    public final long getFolderId() {
        return this.folderId;
    }

    public final int getPageCount() {
        return this.pageCount;
    }

    public final String getPreviewImageUri() {
        return this.previewImageUri;
    }

    public final int getWordCount() {
        return this.wordCount;
    }

    public int hashCode() {
        int iQ = SA.q(this.wordCount, SA.q(this.pageCount, Long.hashCode(this.folderId) * 31, 31), 31);
        String str = this.previewImageUri;
        return iQ + (str == null ? 0 : str.hashCode());
    }

    public String toString() {
        return "FolderSummary(folderId=" + this.folderId + ", pageCount=" + this.pageCount + ", wordCount=" + this.wordCount + ", previewImageUri=" + this.previewImageUri + ")";
    }
}
