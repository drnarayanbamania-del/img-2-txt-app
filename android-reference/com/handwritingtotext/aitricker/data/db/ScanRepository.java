package com.handwritingtotext.aitricker.data.db;

import defpackage.AbstractC0597Up;
import defpackage.AbstractC1753jm0;
import defpackage.AbstractC2412q90;
import defpackage.C2381pu0;
import defpackage.EnumC0251Iq;
import defpackage.InterfaceC0339Ls;
import defpackage.InterfaceC0539Sp;
import defpackage.InterfaceC3336zD;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import kotlin.Metadata;

/*  JADX ERROR: Error in decompile pass: KotlinMetadataDecompile
    java.lang.IllegalArgumentException: Provided Metadata instance does not have metadataVersion in it and therefore is malformed and cannot be read.
    	at kotlin.metadata.jvm.internal.JvmReadUtils.checkMetadataVersionForRead(JvmReadUtils.kt:79)
    	at kotlin.metadata.jvm.internal.JvmReadUtils.readMetadataImpl$org_jetbrains_kotlin_kotlin_metadata_jvm(JvmReadUtils.kt:46)
    	at kotlin.metadata.jvm.KotlinClassMetadata$Companion.readLenient(KotlinClassMetadata.kt:418)
    	at jadx.plugins.kotlin.metadata.utils.KotlinMetadataExtKt.getKotlinClassMetadata(KotlinMetadataExt.kt:68)
    	at jadx.plugins.kotlin.metadata.utils.KmClassWrapper$Companion.getWrapper(KmClassWrapper.kt:31)
    	at jadx.plugins.kotlin.metadata.pass.KotlinMetadataDecompilePass.visit(KotlinMetadataDecompilePass.kt:33)
    	at jadx.plugins.kotlin.metadata.pass.KotlinMetadataDecompilePass.visit(KotlinMetadataDecompilePass.kt:31)
    */
/* JADX INFO: loaded from: classes.dex */
@Metadata
public final class ScanRepository {
    public static final int $stable = 8;
    private final ScanDao scanDao;

    /* JADX INFO: renamed from: com.handwritingtotext.aitricker.data.db.ScanRepository$cleanExpiredTrash$1, reason: invalid class name */
    @Metadata
    @InterfaceC0339Ls(c = "com.handwritingtotext.aitricker.data.db.ScanRepository", f = "ScanRepository.kt", l = {59, 60}, m = "cleanExpiredTrash")
    public static final class AnonymousClass1 extends AbstractC0597Up {
        long J$0;
        Object L$0;
        int label;
        /* synthetic */ Object result;

        public AnonymousClass1(InterfaceC0539Sp<? super AnonymousClass1> interfaceC0539Sp) {
            super(interfaceC0539Sp);
        }

        @Override // defpackage.AbstractC0670Xc
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return ScanRepository.this.cleanExpiredTrash(this);
        }
    }

    public ScanRepository(ScanDao scanDao) {
        this.scanDao = scanDao;
    }

    public static /* synthetic */ InterfaceC3336zD getRecentScans$default(ScanRepository scanRepository, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = 5;
        }
        return scanRepository.getRecentScans(i);
    }

    public static /* synthetic */ Object saveScan$default(ScanRepository scanRepository, String str, String str2, String str3, String str4, InterfaceC0539Sp interfaceC0539Sp, int i, Object obj) {
        if ((i & 8) != 0) {
            str4 = null;
        }
        return scanRepository.saveScan(str, str2, str3, str4, interfaceC0539Sp);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object cleanExpiredTrash(InterfaceC0539Sp<? super List<Long>> interfaceC0539Sp) {
        AnonymousClass1 anonymousClass1;
        ScanRepository scanRepository;
        long j;
        if (interfaceC0539Sp instanceof AnonymousClass1) {
            anonymousClass1 = (AnonymousClass1) interfaceC0539Sp;
            int i = anonymousClass1.label;
            if ((i & Integer.MIN_VALUE) != 0) {
                anonymousClass1.label = i - Integer.MIN_VALUE;
            } else {
                anonymousClass1 = new AnonymousClass1(interfaceC0539Sp);
            }
        } else {
            anonymousClass1 = new AnonymousClass1(interfaceC0539Sp);
        }
        Object expiredTrashIds = anonymousClass1.result;
        EnumC0251Iq enumC0251Iq = EnumC0251Iq.a;
        int i2 = anonymousClass1.label;
        if (i2 == 0) {
            AbstractC2412q90.r(expiredTrashIds);
            long jCurrentTimeMillis = System.currentTimeMillis() - 2592000000L;
            ScanDao scanDao = this.scanDao;
            anonymousClass1.L$0 = this;
            anonymousClass1.J$0 = jCurrentTimeMillis;
            anonymousClass1.label = 1;
            expiredTrashIds = scanDao.getExpiredTrashIds(jCurrentTimeMillis, anonymousClass1);
            if (expiredTrashIds != enumC0251Iq) {
                scanRepository = this;
                j = jCurrentTimeMillis;
            }
        }
        if (i2 != 1) {
            if (i2 != 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            List list = (List) anonymousClass1.L$0;
            AbstractC2412q90.r(expiredTrashIds);
            return list;
        }
        j = anonymousClass1.J$0;
        scanRepository = (ScanRepository) anonymousClass1.L$0;
        AbstractC2412q90.r(expiredTrashIds);
        List list2 = (List) expiredTrashIds;
        ScanDao scanDao2 = scanRepository.scanDao;
        anonymousClass1.L$0 = list2;
        anonymousClass1.label = 2;
        return scanDao2.deleteExpiredTrash(j, anonymousClass1) == enumC0251Iq ? enumC0251Iq : list2;
    }

    public final Object deleteScan(ScanEntity scanEntity, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objDeleteScan = this.scanDao.deleteScan(scanEntity, interfaceC0539Sp);
        return objDeleteScan == EnumC0251Iq.a ? objDeleteScan : C2381pu0.a;
    }

    public final Object deleteScanById(long j, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objDeleteScanById = this.scanDao.deleteScanById(j, interfaceC0539Sp);
        return objDeleteScanById == EnumC0251Iq.a ? objDeleteScanById : C2381pu0.a;
    }

    public final Object emptyTrash(InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objEmptyTrash = this.scanDao.emptyTrash(interfaceC0539Sp);
        return objEmptyTrash == EnumC0251Iq.a ? objEmptyTrash : C2381pu0.a;
    }

    public final InterfaceC3336zD getAllScans() {
        return this.scanDao.getAllScans();
    }

    public final InterfaceC3336zD getDeletedScans() {
        return this.scanDao.getDeletedScans();
    }

    public final InterfaceC3336zD getRecentScans(int i) {
        return this.scanDao.getRecentScans(i);
    }

    public final Object getScanById(long j, InterfaceC0539Sp<? super ScanEntity> interfaceC0539Sp) {
        return this.scanDao.getScanById(j, interfaceC0539Sp);
    }

    public final InterfaceC3336zD getScanCount() {
        return this.scanDao.getScanCount();
    }

    public final Object moveToTrash(List<Long> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objMoveToTrash = this.scanDao.moveToTrash(list, System.currentTimeMillis(), interfaceC0539Sp);
        return objMoveToTrash == EnumC0251Iq.a ? objMoveToTrash : C2381pu0.a;
    }

    public final Object permanentlyDelete(List<Long> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objPermanentlyDelete = this.scanDao.permanentlyDelete(list, interfaceC0539Sp);
        return objPermanentlyDelete == EnumC0251Iq.a ? objPermanentlyDelete : C2381pu0.a;
    }

    public final Object restoreFromTrash(List<Long> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objRestoreFromTrash = this.scanDao.restoreFromTrash(list, interfaceC0539Sp);
        return objRestoreFromTrash == EnumC0251Iq.a ? objRestoreFromTrash : C2381pu0.a;
    }

    public final Object saveScan(String str, String str2, String str3, String str4, InterfaceC0539Sp<? super Long> interfaceC0539Sp) {
        List listSingletonList;
        int iEnd = 0;
        if (!AbstractC1753jm0.H(str2)) {
            String string = AbstractC1753jm0.T(str2).toString();
            Matcher matcher = Pattern.compile("\\s+").matcher(string);
            if (matcher.find()) {
                ArrayList arrayList = new ArrayList(10);
                do {
                    arrayList.add(string.subSequence(iEnd, matcher.start()).toString());
                    iEnd = matcher.end();
                } while (matcher.find());
                arrayList.add(string.subSequence(iEnd, string.length()).toString());
                listSingletonList = arrayList;
            } else {
                listSingletonList = Collections.singletonList(string.toString());
            }
            iEnd = listSingletonList.size();
        }
        return this.scanDao.insertScan(new ScanEntity(0L, str, str2, str3, iEnd, str2.length(), str4, 0L, false, null, null, 0, 3969, null), interfaceC0539Sp);
    }

    public final InterfaceC3336zD searchScans(String str) {
        return this.scanDao.searchScans(str);
    }

    public final Object updateImageUri(long j, String str, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objUpdateImageUri = this.scanDao.updateImageUri(j, str, interfaceC0539Sp);
        return objUpdateImageUri == EnumC0251Iq.a ? objUpdateImageUri : C2381pu0.a;
    }

    public final Object updateScan(ScanEntity scanEntity, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objUpdateScan = this.scanDao.updateScan(scanEntity, interfaceC0539Sp);
        return objUpdateScan == EnumC0251Iq.a ? objUpdateScan : C2381pu0.a;
    }
}
