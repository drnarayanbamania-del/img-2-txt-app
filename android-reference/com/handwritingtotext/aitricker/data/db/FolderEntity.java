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
public final class FolderEntity {
    public static final int $stable = 0;
    private final long createdAt;
    private final Long deletedAt;
    private final long id;
    private final boolean isDeleted;
    private final String name;
    private final String pool;
    private final String serverKey;

    public FolderEntity(long j, String str, long j2, boolean z, Long l, String str2, String str3) {
        this.id = j;
        this.name = str;
        this.createdAt = j2;
        this.isDeleted = z;
        this.deletedAt = l;
        this.serverKey = str2;
        this.pool = str3;
    }

    public static /* synthetic */ FolderEntity copy$default(FolderEntity folderEntity, long j, String str, long j2, boolean z, Long l, String str2, String str3, int i, Object obj) {
        if ((i & 1) != 0) {
            j = folderEntity.id;
        }
        long j3 = j;
        if ((i & 2) != 0) {
            str = folderEntity.name;
        }
        String str4 = str;
        if ((i & 4) != 0) {
            j2 = folderEntity.createdAt;
        }
        return folderEntity.copy(j3, str4, j2, (i & 8) != 0 ? folderEntity.isDeleted : z, (i & 16) != 0 ? folderEntity.deletedAt : l, (i & 32) != 0 ? folderEntity.serverKey : str2, (i & 64) != 0 ? folderEntity.pool : str3);
    }

    public final long component1() {
        return this.id;
    }

    public final String component2() {
        return this.name;
    }

    public final long component3() {
        return this.createdAt;
    }

    public final boolean component4() {
        return this.isDeleted;
    }

    public final Long component5() {
        return this.deletedAt;
    }

    public final String component6() {
        return this.serverKey;
    }

    public final String component7() {
        return this.pool;
    }

    public final FolderEntity copy(long j, String str, long j2, boolean z, Long l, String str2, String str3) {
        return new FolderEntity(j, str, j2, z, l, str2, str3);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FolderEntity)) {
            return false;
        }
        FolderEntity folderEntity = (FolderEntity) obj;
        return this.id == folderEntity.id && AbstractC1205eN.n(this.name, folderEntity.name) && this.createdAt == folderEntity.createdAt && this.isDeleted == folderEntity.isDeleted && AbstractC1205eN.n(this.deletedAt, folderEntity.deletedAt) && AbstractC1205eN.n(this.serverKey, folderEntity.serverKey) && AbstractC1205eN.n(this.pool, folderEntity.pool);
    }

    public final long getCreatedAt() {
        return this.createdAt;
    }

    public final Long getDeletedAt() {
        return this.deletedAt;
    }

    public final long getId() {
        return this.id;
    }

    public final String getName() {
        return this.name;
    }

    public final String getPool() {
        return this.pool;
    }

    public final String getServerKey() {
        return this.serverKey;
    }

    public int hashCode() {
        int iC = AbstractC1755jn0.c(SA.d(AbstractC1755jn0.b(Long.hashCode(this.id) * 31, 31, this.name), 31, this.createdAt), 31, this.isDeleted);
        Long l = this.deletedAt;
        return this.pool.hashCode() + AbstractC1755jn0.b((iC + (l == null ? 0 : l.hashCode())) * 31, 31, this.serverKey);
    }

    public final boolean isDeleted() {
        return this.isDeleted;
    }

    public String toString() {
        return "FolderEntity(id=" + this.id + ", name=" + this.name + ", createdAt=" + this.createdAt + ", isDeleted=" + this.isDeleted + ", deletedAt=" + this.deletedAt + ", serverKey=" + this.serverKey + ", pool=" + this.pool + ")";
    }

    public /* synthetic */ FolderEntity(long j, String str, long j2, boolean z, Long l, String str2, String str3, int i, AbstractC0571Ts abstractC0571Ts) {
        this((i & 1) != 0 ? 0L : j, str, (i & 4) != 0 ? System.currentTimeMillis() : j2, (i & 8) != 0 ? false : z, (i & 16) != 0 ? null : l, (i & 32) != 0 ? "" : str2, (i & 64) != 0 ? "batch" : str3);
    }
}
