package com.handwritingtotext.aitricker.data.db;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1205eN;
import defpackage.AbstractC1755jn0;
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
public final class ScanEntity {
    public static final int $stable = 0;
    private final int charCount;
    private final long createdAt;
    private final Long deletedAt;
    private final String extractedText;
    private final Long folderId;
    private final long id;
    private final String imageUri;
    private final boolean isDeleted;
    private final String language;
    private final int pageOrder;
    private final String title;
    private final int wordCount;

    public ScanEntity(long j, String str, String str2, String str3, int i, int i2, String str4, long j2, boolean z, Long l, Long l2, int i3) {
        this.id = j;
        this.title = str;
        this.extractedText = str2;
        this.language = str3;
        this.wordCount = i;
        this.charCount = i2;
        this.imageUri = str4;
        this.createdAt = j2;
        this.isDeleted = z;
        this.deletedAt = l;
        this.folderId = l2;
        this.pageOrder = i3;
    }

    public final long component1() {
        return this.id;
    }

    public final Long component10() {
        return this.deletedAt;
    }

    public final Long component11() {
        return this.folderId;
    }

    public final int component12() {
        return this.pageOrder;
    }

    public final String component2() {
        return this.title;
    }

    public final String component3() {
        return this.extractedText;
    }

    public final String component4() {
        return this.language;
    }

    public final int component5() {
        return this.wordCount;
    }

    public final int component6() {
        return this.charCount;
    }

    public final String component7() {
        return this.imageUri;
    }

    public final long component8() {
        return this.createdAt;
    }

    public final boolean component9() {
        return this.isDeleted;
    }

    public final ScanEntity copy(long j, String str, String str2, String str3, int i, int i2, String str4, long j2, boolean z, Long l, Long l2, int i3) {
        return new ScanEntity(j, str, str2, str3, i, i2, str4, j2, z, l, l2, i3);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ScanEntity)) {
            return false;
        }
        ScanEntity scanEntity = (ScanEntity) obj;
        return this.id == scanEntity.id && AbstractC1205eN.n(this.title, scanEntity.title) && AbstractC1205eN.n(this.extractedText, scanEntity.extractedText) && AbstractC1205eN.n(this.language, scanEntity.language) && this.wordCount == scanEntity.wordCount && this.charCount == scanEntity.charCount && AbstractC1205eN.n(this.imageUri, scanEntity.imageUri) && this.createdAt == scanEntity.createdAt && this.isDeleted == scanEntity.isDeleted && AbstractC1205eN.n(this.deletedAt, scanEntity.deletedAt) && AbstractC1205eN.n(this.folderId, scanEntity.folderId) && this.pageOrder == scanEntity.pageOrder;
    }

    public final int getCharCount() {
        return this.charCount;
    }

    public final long getCreatedAt() {
        return this.createdAt;
    }

    public final Long getDeletedAt() {
        return this.deletedAt;
    }

    public final String getExtractedText() {
        return this.extractedText;
    }

    public final Long getFolderId() {
        return this.folderId;
    }

    public final long getId() {
        return this.id;
    }

    public final String getImageUri() {
        return this.imageUri;
    }

    public final String getLanguage() {
        return this.language;
    }

    public final int getPageOrder() {
        return this.pageOrder;
    }

    public final String getTitle() {
        return this.title;
    }

    public final int getWordCount() {
        return this.wordCount;
    }

    public int hashCode() {
        int iQ = SA.q(this.charCount, SA.q(this.wordCount, AbstractC1755jn0.b(AbstractC1755jn0.b(AbstractC1755jn0.b(Long.hashCode(this.id) * 31, 31, this.title), 31, this.extractedText), 31, this.language), 31), 31);
        String str = this.imageUri;
        int iC = AbstractC1755jn0.c(SA.d((iQ + (str == null ? 0 : str.hashCode())) * 31, 31, this.createdAt), 31, this.isDeleted);
        Long l = this.deletedAt;
        int iHashCode = (iC + (l == null ? 0 : l.hashCode())) * 31;
        Long l2 = this.folderId;
        return Integer.hashCode(this.pageOrder) + ((iHashCode + (l2 != null ? l2.hashCode() : 0)) * 31);
    }

    public final boolean isDeleted() {
        return this.isDeleted;
    }

    public String toString() {
        return "ScanEntity(id=" + this.id + ", title=" + this.title + ", extractedText=" + this.extractedText + ", language=" + this.language + ", wordCount=" + this.wordCount + ", charCount=" + this.charCount + ", imageUri=" + this.imageUri + ", createdAt=" + this.createdAt + ", isDeleted=" + this.isDeleted + ", deletedAt=" + this.deletedAt + ", folderId=" + this.folderId + ", pageOrder=" + this.pageOrder + ")";
    }

    public /* synthetic */ ScanEntity(long j, String str, String str2, String str3, int i, int i2, String str4, long j2, boolean z, Long l, Long l2, int i3, int i4, AbstractC0571Ts abstractC0571Ts) {
        this((i4 & 1) != 0 ? 0L : j, str, str2, str3, i, i2, str4, (i4 & 128) != 0 ? System.currentTimeMillis() : j2, (i4 & 256) != 0 ? false : z, (i4 & 512) != 0 ? null : l, (i4 & 1024) != 0 ? null : l2, (i4 & 2048) != 0 ? 0 : i3);
    }
}
