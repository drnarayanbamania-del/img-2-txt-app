package com.handwritingtotext.aitricker.data.db;

import defpackage.C2381pu0;
import defpackage.InterfaceC0539Sp;
import defpackage.InterfaceC3336zD;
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
public interface FolderDao {
    Object deleteAll(InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object deleteExpiredTrash(long j, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object emptyTrash(InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    InterfaceC3336zD getActiveFolders();

    InterfaceC3336zD getActiveFoldersByPool(String str);

    Object getAllFoldersForBackup(InterfaceC0539Sp<? super List<FolderEntity>> interfaceC0539Sp);

    InterfaceC3336zD getDeletedFolders();

    Object getFolderById(long j, InterfaceC0539Sp<? super FolderEntity> interfaceC0539Sp);

    Object getFolderSummaries(InterfaceC0539Sp<? super List<FolderSummary>> interfaceC0539Sp);

    InterfaceC3336zD getPageCount(long j);

    Object getServerKey(long j, InterfaceC0539Sp<? super String> interfaceC0539Sp);

    Object insertAll(List<FolderEntity> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object insertFolder(FolderEntity folderEntity, InterfaceC0539Sp<? super Long> interfaceC0539Sp);

    Object permanentlyDeleteFolders(List<Long> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object renameFolder(long j, String str, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object restoreFolders(List<Long> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object setServerKeyIfMissing(long j, String str, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object softDeleteFolder(long j, long j2, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object softDeleteFolders(List<Long> list, long j, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);
}
