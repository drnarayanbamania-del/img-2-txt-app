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
public interface ScanDao {
    Object deleteAll(InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object deleteExpiredTrash(long j, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object deleteScan(ScanEntity scanEntity, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object deleteScanById(long j, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object emptyTrash(InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    InterfaceC3336zD getAllScans();

    Object getAllScansForBackup(InterfaceC0539Sp<? super List<ScanEntity>> interfaceC0539Sp);

    InterfaceC3336zD getDeletedScans();

    Object getExpiredTrashIds(long j, InterfaceC0539Sp<? super List<Long>> interfaceC0539Sp);

    Object getMaxPageOrder(long j, InterfaceC0539Sp<? super Integer> interfaceC0539Sp);

    InterfaceC3336zD getPagesByFolder(long j);

    InterfaceC3336zD getRecentScans(int i);

    Object getScanById(long j, InterfaceC0539Sp<? super ScanEntity> interfaceC0539Sp);

    InterfaceC3336zD getScanCount();

    Object insertAll(List<ScanEntity> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object insertScan(ScanEntity scanEntity, InterfaceC0539Sp<? super Long> interfaceC0539Sp);

    Object moveToTrash(List<Long> list, long j, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object permanentlyDelete(List<Long> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object permanentlyDeletePagesByFolder(long j, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object restoreFromTrash(List<Long> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object restorePagesByFolder(long j, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    InterfaceC3336zD searchScans(String str);

    Object softDeletePagesByFolder(long j, long j2, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object updateImageUri(long j, String str, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);

    Object updateScan(ScanEntity scanEntity, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp);
}
