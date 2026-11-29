package com.handwritingtotext.aitricker.data.db;

import defpackage.AbstractC0571Ts;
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
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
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
public final class FolderRepository {
    public static final int $stable = 0;
    public static final Companion Companion = new Companion(null);
    private final FolderDao folderDao;
    private final ScanDao scanDao;

    @Metadata
    public static final class Companion {
        public /* synthetic */ Companion(AbstractC0571Ts abstractC0571Ts) {
            this();
        }

        public final String newServerKey() {
            return UUID.randomUUID().toString();
        }

        private Companion() {
        }
    }

    /* JADX INFO: renamed from: com.handwritingtotext.aitricker.data.db.FolderRepository$addPageToFolder$1, reason: invalid class name */
    @Metadata
    @InterfaceC0339Ls(c = "com.handwritingtotext.aitricker.data.db.FolderRepository", f = "FolderRepository.kt", l = {145, 157}, m = "addPageToFolder")
    public static final class AnonymousClass1 extends AbstractC0597Up {
        int I$0;
        long J$0;
        Object L$0;
        Object L$1;
        Object L$2;
        Object L$3;
        Object L$4;
        int label;
        /* synthetic */ Object result;

        public AnonymousClass1(InterfaceC0539Sp<? super AnonymousClass1> interfaceC0539Sp) {
            super(interfaceC0539Sp);
        }

        @Override // defpackage.AbstractC0670Xc
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return FolderRepository.this.addPageToFolder(0L, null, null, null, null, this);
        }
    }

    /* JADX INFO: renamed from: com.handwritingtotext.aitricker.data.db.FolderRepository$moveToTrash$1, reason: invalid class name and case insensitive filesystem */
    @Metadata
    @InterfaceC0339Ls(c = "com.handwritingtotext.aitricker.data.db.FolderRepository", f = "FolderRepository.kt", l = {162, 163}, m = "moveToTrash")
    public static final class C10391 extends AbstractC0597Up {
        long J$0;
        long J$1;
        Object L$0;
        int label;
        /* synthetic */ Object result;

        public C10391(InterfaceC0539Sp<? super C10391> interfaceC0539Sp) {
            super(interfaceC0539Sp);
        }

        @Override // defpackage.AbstractC0670Xc
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return FolderRepository.this.moveToTrash(0L, this);
        }
    }

    /* JADX INFO: renamed from: com.handwritingtotext.aitricker.data.db.FolderRepository$moveToTrash$2, reason: invalid class name */
    @Metadata
    @InterfaceC0339Ls(c = "com.handwritingtotext.aitricker.data.db.FolderRepository", f = "FolderRepository.kt", l = {168, 169}, m = "moveToTrash")
    public static final class AnonymousClass2 extends AbstractC0597Up {
        long J$0;
        Object L$0;
        Object L$1;
        int label;
        /* synthetic */ Object result;

        public AnonymousClass2(InterfaceC0539Sp<? super AnonymousClass2> interfaceC0539Sp) {
            super(interfaceC0539Sp);
        }

        @Override // defpackage.AbstractC0670Xc
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return FolderRepository.this.moveToTrash((List<Long>) null, this);
        }
    }

    /* JADX INFO: renamed from: com.handwritingtotext.aitricker.data.db.FolderRepository$permanentlyDelete$1, reason: invalid class name and case insensitive filesystem */
    @Metadata
    @InterfaceC0339Ls(c = "com.handwritingtotext.aitricker.data.db.FolderRepository", f = "FolderRepository.kt", l = {178, 179}, m = "permanentlyDelete")
    public static final class C10401 extends AbstractC0597Up {
        Object L$0;
        Object L$1;
        Object L$2;
        int label;
        /* synthetic */ Object result;

        public C10401(InterfaceC0539Sp<? super C10401> interfaceC0539Sp) {
            super(interfaceC0539Sp);
        }

        @Override // defpackage.AbstractC0670Xc
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return FolderRepository.this.permanentlyDelete(null, this);
        }
    }

    /* JADX INFO: renamed from: com.handwritingtotext.aitricker.data.db.FolderRepository$restoreFromTrash$1, reason: invalid class name and case insensitive filesystem */
    @Metadata
    @InterfaceC0339Ls(c = "com.handwritingtotext.aitricker.data.db.FolderRepository", f = "FolderRepository.kt", l = {173, 174}, m = "restoreFromTrash")
    public static final class C10411 extends AbstractC0597Up {
        Object L$0;
        Object L$1;
        int label;
        /* synthetic */ Object result;

        public C10411(InterfaceC0539Sp<? super C10411> interfaceC0539Sp) {
            super(interfaceC0539Sp);
        }

        @Override // defpackage.AbstractC0670Xc
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return FolderRepository.this.restoreFromTrash(null, this);
        }
    }

    /* JADX INFO: renamed from: com.handwritingtotext.aitricker.data.db.FolderRepository$serverKeyForScan$1, reason: invalid class name and case insensitive filesystem */
    @Metadata
    @InterfaceC0339Ls(c = "com.handwritingtotext.aitricker.data.db.FolderRepository", f = "FolderRepository.kt", l = {124, 127, 128}, m = "serverKeyForScan")
    public static final class C10421 extends AbstractC0597Up {
        long J$0;
        Object L$0;
        int label;
        /* synthetic */ Object result;

        public C10421(InterfaceC0539Sp<? super C10421> interfaceC0539Sp) {
            super(interfaceC0539Sp);
        }

        @Override // defpackage.AbstractC0670Xc
        public final Object invokeSuspend(Object obj) {
            this.result = obj;
            this.label |= Integer.MIN_VALUE;
            return FolderRepository.this.serverKeyForScan(0L, this);
        }
    }

    public FolderRepository(FolderDao folderDao, ScanDao scanDao) {
        this.folderDao = folderDao;
        this.scanDao = scanDao;
    }

    public static /* synthetic */ Object addPageToFolder$default(FolderRepository folderRepository, long j, String str, String str2, String str3, String str4, InterfaceC0539Sp interfaceC0539Sp, int i, Object obj) {
        if ((i & 16) != 0) {
            str4 = null;
        }
        return folderRepository.addPageToFolder(j, str, str2, str3, str4, interfaceC0539Sp);
    }

    public static /* synthetic */ Object createFolder$default(FolderRepository folderRepository, String str, String str2, String str3, InterfaceC0539Sp interfaceC0539Sp, int i, Object obj) {
        if ((i & 2) != 0) {
            str2 = "batch";
        }
        if ((i & 4) != 0) {
            str3 = Companion.newServerKey();
        }
        return folderRepository.createFolder(str, str2, str3, interfaceC0539Sp);
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0019  */
    public final Object addPageToFolder(long j, String str, String str2, String str3, String str4, InterfaceC0539Sp<? super Long> interfaceC0539Sp) {
        AnonymousClass1 anonymousClass1;
        List listSingletonList;
        int size;
        long j2;
        int i;
        String str5;
        String str6;
        String str7;
        FolderRepository folderRepository;
        String str8;
        if (interfaceC0539Sp instanceof AnonymousClass1) {
            anonymousClass1 = (AnonymousClass1) interfaceC0539Sp;
            int i2 = anonymousClass1.label;
            if ((i2 & Integer.MIN_VALUE) != 0) {
                anonymousClass1.label = i2 - Integer.MIN_VALUE;
            } else {
                anonymousClass1 = new AnonymousClass1(interfaceC0539Sp);
            }
        } else {
            anonymousClass1 = new AnonymousClass1(interfaceC0539Sp);
        }
        Object obj = anonymousClass1.result;
        EnumC0251Iq enumC0251Iq = EnumC0251Iq.a;
        int i3 = anonymousClass1.label;
        if (i3 == 0) {
            AbstractC2412q90.r(obj);
            int iEnd = 0;
            if (AbstractC1753jm0.H(str2)) {
                size = 0;
            } else {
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
                size = listSingletonList.size();
            }
            ScanDao scanDao = this.scanDao;
            anonymousClass1.L$0 = this;
            anonymousClass1.L$1 = str;
            anonymousClass1.L$2 = str2;
            anonymousClass1.L$3 = str3;
            anonymousClass1.L$4 = str4;
            anonymousClass1.J$0 = j;
            anonymousClass1.I$0 = size;
            anonymousClass1.label = 1;
            Object maxPageOrder = scanDao.getMaxPageOrder(j, anonymousClass1);
            if (maxPageOrder != enumC0251Iq) {
                j2 = j;
                i = size;
                obj = maxPageOrder;
                str5 = str2;
                str6 = str3;
                str7 = str4;
                folderRepository = this;
                str8 = str;
            }
        }
        if (i3 != 1) {
            if (i3 != 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            AbstractC2412q90.r(obj);
            return obj;
        }
        int i4 = anonymousClass1.I$0;
        j2 = anonymousClass1.J$0;
        String str9 = (String) anonymousClass1.L$4;
        String str10 = (String) anonymousClass1.L$3;
        String str11 = (String) anonymousClass1.L$2;
        String str12 = (String) anonymousClass1.L$1;
        FolderRepository folderRepository2 = (FolderRepository) anonymousClass1.L$0;
        AbstractC2412q90.r(obj);
        i = i4;
        str7 = str9;
        str6 = str10;
        str5 = str11;
        str8 = str12;
        folderRepository = folderRepository2;
        ScanEntity scanEntity = new ScanEntity(0L, str8, str5, str6, i, str5.length(), str7, 0L, false, null, new Long(j2), ((Number) obj).intValue() + 1, 897, null);
        ScanDao scanDao2 = folderRepository.scanDao;
        anonymousClass1.L$0 = null;
        anonymousClass1.L$1 = null;
        anonymousClass1.L$2 = null;
        anonymousClass1.L$3 = null;
        anonymousClass1.L$4 = null;
        anonymousClass1.label = 2;
        Object objInsertScan = scanDao2.insertScan(scanEntity, anonymousClass1);
        return objInsertScan == enumC0251Iq ? enumC0251Iq : objInsertScan;
    }

    public final Object cleanExpiredTrash(InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objDeleteExpiredTrash = this.folderDao.deleteExpiredTrash(System.currentTimeMillis() - 2592000000L, interfaceC0539Sp);
        return objDeleteExpiredTrash == EnumC0251Iq.a ? objDeleteExpiredTrash : C2381pu0.a;
    }

    public final Object createFolder(String str, String str2, String str3, InterfaceC0539Sp<? super Long> interfaceC0539Sp) {
        return this.folderDao.insertFolder(new FolderEntity(0L, str, 0L, false, null, str3, str2, 29, null), interfaceC0539Sp);
    }

    public final Object emptyTrash(InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objEmptyTrash = this.folderDao.emptyTrash(interfaceC0539Sp);
        return objEmptyTrash == EnumC0251Iq.a ? objEmptyTrash : C2381pu0.a;
    }

    public final InterfaceC3336zD getActiveFolders() {
        return this.folderDao.getActiveFolders();
    }

    public final InterfaceC3336zD getActiveFoldersByPool(String str) {
        return this.folderDao.getActiveFoldersByPool(str);
    }

    public final InterfaceC3336zD getDeletedFolders() {
        return this.folderDao.getDeletedFolders();
    }

    public final Object getFolderById(long j, InterfaceC0539Sp<? super FolderEntity> interfaceC0539Sp) {
        return this.folderDao.getFolderById(j, interfaceC0539Sp);
    }

    public final Object getFolderSummaries(InterfaceC0539Sp<? super List<FolderSummary>> interfaceC0539Sp) {
        return this.folderDao.getFolderSummaries(interfaceC0539Sp);
    }

    public final InterfaceC3336zD getPageCount(long j) {
        return this.folderDao.getPageCount(j);
    }

    public final InterfaceC3336zD getPagesByFolder(long j) {
        return this.scanDao.getPagesByFolder(j);
    }

    public final Object getServerKey(long j, InterfaceC0539Sp<? super String> interfaceC0539Sp) {
        return this.folderDao.getServerKey(j, interfaceC0539Sp);
    }

    /* JADX WARN: Code duplicated, block: B:8:0x0014  */
    /* JADX WARN: Code restructure failed: missing block: B:22:0x0068, code lost:
    
        if (r1.softDeletePagesByFolder(r2, r4, r6) == r0) goto L23;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public final java.lang.Object moveToTrash(long r9, defpackage.InterfaceC0539Sp<? super defpackage.C2381pu0> r11) {
        /*
            r8 = this;
            boolean r0 = r11 instanceof com.handwritingtotext.aitricker.data.db.FolderRepository.C10391
            if (r0 == 0) goto L14
            r0 = r11
            com.handwritingtotext.aitricker.data.db.FolderRepository$moveToTrash$1 r0 = (com.handwritingtotext.aitricker.data.db.FolderRepository.C10391) r0
            int r1 = r0.label
            r2 = -2147483648(0xffffffff80000000, float:-0.0)
            r3 = r1 & r2
            if (r3 == 0) goto L14
            int r1 = r1 - r2
            r0.label = r1
        L12:
            r6 = r0
            goto L1a
        L14:
            com.handwritingtotext.aitricker.data.db.FolderRepository$moveToTrash$1 r0 = new com.handwritingtotext.aitricker.data.db.FolderRepository$moveToTrash$1
            r0.<init>(r11)
            goto L12
        L1a:
            java.lang.Object r11 = r6.result
            Iq r0 = defpackage.EnumC0251Iq.a
            int r1 = r6.label
            r7 = 2
            r2 = 1
            if (r1 == 0) goto L43
            if (r1 == r2) goto L34
            if (r1 != r7) goto L2c
            defpackage.AbstractC2412q90.r(r11)
            goto L6b
        L2c:
            java.lang.IllegalStateException r9 = new java.lang.IllegalStateException
            java.lang.String r10 = "call to 'resume' before 'invoke' with coroutine"
            r9.<init>(r10)
            throw r9
        L34:
            long r9 = r6.J$1
            long r1 = r6.J$0
            java.lang.Object r3 = r6.L$0
            com.handwritingtotext.aitricker.data.db.FolderRepository r3 = (com.handwritingtotext.aitricker.data.db.FolderRepository) r3
            defpackage.AbstractC2412q90.r(r11)
            r4 = r9
            r9 = r3
            r2 = r1
            goto L5d
        L43:
            defpackage.AbstractC2412q90.r(r11)
            long r4 = java.lang.System.currentTimeMillis()
            com.handwritingtotext.aitricker.data.db.FolderDao r1 = r8.folderDao
            r6.L$0 = r8
            r6.J$0 = r9
            r6.J$1 = r4
            r6.label = r2
            r2 = r9
            java.lang.Object r9 = r1.softDeleteFolder(r2, r4, r6)
            if (r9 != r0) goto L5c
            goto L6a
        L5c:
            r9 = r8
        L5d:
            com.handwritingtotext.aitricker.data.db.ScanDao r1 = r9.scanDao
            r9 = 0
            r6.L$0 = r9
            r6.label = r7
            java.lang.Object r9 = r1.softDeletePagesByFolder(r2, r4, r6)
            if (r9 != r0) goto L6b
        L6a:
            return r0
        L6b:
            pu0 r9 = defpackage.C2381pu0.a
            return r9
        */
        throw new UnsupportedOperationException("Method not decompiled: com.handwritingtotext.aitricker.data.db.FolderRepository.moveToTrash(long, Sp):java.lang.Object");
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Code restructure failed: missing block: B:23:0x007e, code lost:
    
        if (r9.permanentlyDeleteFolders(r10, r0) == r1) goto L24;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public final java.lang.Object permanentlyDelete(java.util.List<java.lang.Long> r9, defpackage.InterfaceC0539Sp<? super defpackage.C2381pu0> r10) {
        /*
            r8 = this;
            boolean r0 = r10 instanceof com.handwritingtotext.aitricker.data.db.FolderRepository.C10401
            if (r0 == 0) goto L13
            r0 = r10
            com.handwritingtotext.aitricker.data.db.FolderRepository$permanentlyDelete$1 r0 = (com.handwritingtotext.aitricker.data.db.FolderRepository.C10401) r0
            int r1 = r0.label
            r2 = -2147483648(0xffffffff80000000, float:-0.0)
            r3 = r1 & r2
            if (r3 == 0) goto L13
            int r1 = r1 - r2
            r0.label = r1
            goto L18
        L13:
            com.handwritingtotext.aitricker.data.db.FolderRepository$permanentlyDelete$1 r0 = new com.handwritingtotext.aitricker.data.db.FolderRepository$permanentlyDelete$1
            r0.<init>(r10)
        L18:
            java.lang.Object r10 = r0.result
            Iq r1 = defpackage.EnumC0251Iq.a
            int r2 = r0.label
            r3 = 2
            r4 = 1
            if (r2 == 0) goto L43
            if (r2 == r4) goto L32
            if (r2 != r3) goto L2a
            defpackage.AbstractC2412q90.r(r10)
            goto L81
        L2a:
            java.lang.IllegalStateException r9 = new java.lang.IllegalStateException
            java.lang.String r10 = "call to 'resume' before 'invoke' with coroutine"
            r9.<init>(r10)
            throw r9
        L32:
            java.lang.Object r9 = r0.L$2
            java.util.Iterator r9 = (java.util.Iterator) r9
            java.lang.Object r2 = r0.L$1
            java.util.List r2 = (java.util.List) r2
            java.lang.Object r5 = r0.L$0
            com.handwritingtotext.aitricker.data.db.FolderRepository r5 = (com.handwritingtotext.aitricker.data.db.FolderRepository) r5
            defpackage.AbstractC2412q90.r(r10)
            r10 = r2
            goto L4e
        L43:
            defpackage.AbstractC2412q90.r(r10)
            java.util.Iterator r10 = r9.iterator()
            r5 = r10
            r10 = r9
            r9 = r5
            r5 = r8
        L4e:
            boolean r2 = r9.hasNext()
            if (r2 == 0) goto L6f
            java.lang.Object r2 = r9.next()
            java.lang.Number r2 = (java.lang.Number) r2
            long r6 = r2.longValue()
            com.handwritingtotext.aitricker.data.db.ScanDao r2 = r5.scanDao
            r0.L$0 = r5
            r0.L$1 = r10
            r0.L$2 = r9
            r0.label = r4
            java.lang.Object r2 = r2.permanentlyDeletePagesByFolder(r6, r0)
            if (r2 != r1) goto L4e
            goto L80
        L6f:
            com.handwritingtotext.aitricker.data.db.FolderDao r9 = r5.folderDao
            r2 = 0
            r0.L$0 = r2
            r0.L$1 = r2
            r0.L$2 = r2
            r0.label = r3
            java.lang.Object r9 = r9.permanentlyDeleteFolders(r10, r0)
            if (r9 != r1) goto L81
        L80:
            return r1
        L81:
            pu0 r9 = defpackage.C2381pu0.a
            return r9
        */
        throw new UnsupportedOperationException("Method not decompiled: com.handwritingtotext.aitricker.data.db.FolderRepository.permanentlyDelete(java.util.List, Sp):java.lang.Object");
    }

    public final Object renameFolder(long j, String str, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object objRenameFolder = this.folderDao.renameFolder(j, str, interfaceC0539Sp);
        return objRenameFolder == EnumC0251Iq.a ? objRenameFolder : C2381pu0.a;
    }

    /* JADX WARN: Code duplicated, block: B:23:0x0063  */
    /* JADX WARN: Code duplicated, block: B:29:0x007b A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:31:? A[LOOP:0: B:21:0x005d->B:31:?, LOOP_END, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object restoreFromTrash(List<Long> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        C10411 c10411;
        FolderRepository folderRepository;
        Iterator it;
        long jLongValue;
        ScanDao scanDao;
        if (interfaceC0539Sp instanceof C10411) {
            c10411 = (C10411) interfaceC0539Sp;
            int i = c10411.label;
            if ((i & Integer.MIN_VALUE) != 0) {
                c10411.label = i - Integer.MIN_VALUE;
            } else {
                c10411 = new C10411(interfaceC0539Sp);
            }
        } else {
            c10411 = new C10411(interfaceC0539Sp);
        }
        Object obj = c10411.result;
        EnumC0251Iq enumC0251Iq = EnumC0251Iq.a;
        int i2 = c10411.label;
        if (i2 == 0) {
            AbstractC2412q90.r(obj);
            FolderDao folderDao = this.folderDao;
            c10411.L$0 = this;
            c10411.L$1 = list;
            c10411.label = 1;
            if (folderDao.restoreFolders(list, c10411) != enumC0251Iq) {
                folderRepository = this;
            }
            return enumC0251Iq;
        }
        if (i2 == 1) {
            list = (List) c10411.L$1;
            folderRepository = (FolderRepository) c10411.L$0;
            AbstractC2412q90.r(obj);
        } else {
            if (i2 != 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            it = (Iterator) c10411.L$1;
            folderRepository = (FolderRepository) c10411.L$0;
            AbstractC2412q90.r(obj);
        }
        while (it.hasNext()) {
            jLongValue = ((Number) it.next()).longValue();
            scanDao = folderRepository.scanDao;
            c10411.L$0 = folderRepository;
            c10411.L$1 = it;
            c10411.label = 2;
            if (scanDao.restorePagesByFolder(jLongValue, c10411) == enumC0251Iq) {
                return enumC0251Iq;
            }
        }
        return C2381pu0.a;
        it = list.iterator();
        while (it.hasNext()) {
            jLongValue = ((Number) it.next()).longValue();
            scanDao = folderRepository.scanDao;
            c10411.L$0 = folderRepository;
            c10411.L$1 = it;
            c10411.label = 2;
            if (scanDao.restorePagesByFolder(jLongValue, c10411) == enumC0251Iq) {
                return enumC0251Iq;
            }
        }
        return C2381pu0.a;
    }

    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    /* JADX WARN: Code restructure failed: missing block: B:32:0x0082, code lost:
    
        if (r10 == r1) goto L33;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public final java.lang.Object serverKeyForScan(long r8, defpackage.InterfaceC0539Sp<? super java.lang.String> r10) {
        /*
            r7 = this;
            boolean r0 = r10 instanceof com.handwritingtotext.aitricker.data.db.FolderRepository.C10421
            if (r0 == 0) goto L13
            r0 = r10
            com.handwritingtotext.aitricker.data.db.FolderRepository$serverKeyForScan$1 r0 = (com.handwritingtotext.aitricker.data.db.FolderRepository.C10421) r0
            int r1 = r0.label
            r2 = -2147483648(0xffffffff80000000, float:-0.0)
            r3 = r1 & r2
            if (r3 == 0) goto L13
            int r1 = r1 - r2
            r0.label = r1
            goto L18
        L13:
            com.handwritingtotext.aitricker.data.db.FolderRepository$serverKeyForScan$1 r0 = new com.handwritingtotext.aitricker.data.db.FolderRepository$serverKeyForScan$1
            r0.<init>(r10)
        L18:
            java.lang.Object r10 = r0.result
            Iq r1 = defpackage.EnumC0251Iq.a
            int r2 = r0.label
            r3 = 3
            r4 = 2
            r5 = 1
            r6 = 0
            if (r2 == 0) goto L4a
            if (r2 == r5) goto L40
            if (r2 == r4) goto L36
            if (r2 != r3) goto L2e
            defpackage.AbstractC2412q90.r(r10)
            goto L85
        L2e:
            java.lang.IllegalStateException r8 = new java.lang.IllegalStateException
            java.lang.String r9 = "call to 'resume' before 'invoke' with coroutine"
            r8.<init>(r9)
            throw r8
        L36:
            long r8 = r0.J$0
            java.lang.Object r2 = r0.L$0
            com.handwritingtotext.aitricker.data.db.FolderRepository r2 = (com.handwritingtotext.aitricker.data.db.FolderRepository) r2
            defpackage.AbstractC2412q90.r(r10)
            goto L7a
        L40:
            long r8 = r0.J$0
            java.lang.Object r2 = r0.L$0
            com.handwritingtotext.aitricker.data.db.FolderRepository r2 = (com.handwritingtotext.aitricker.data.db.FolderRepository) r2
            defpackage.AbstractC2412q90.r(r10)
            goto L5b
        L4a:
            defpackage.AbstractC2412q90.r(r10)
            r0.L$0 = r7
            r0.J$0 = r8
            r0.label = r5
            java.lang.Object r10 = r7.getServerKey(r8, r0)
            if (r10 != r1) goto L5a
            goto L84
        L5a:
            r2 = r7
        L5b:
            java.lang.String r10 = (java.lang.String) r10
            if (r10 != 0) goto L60
            return r6
        L60:
            int r5 = r10.length()
            if (r5 <= 0) goto L67
            return r10
        L67:
            com.handwritingtotext.aitricker.data.db.FolderRepository$Companion r10 = com.handwritingtotext.aitricker.data.db.FolderRepository.Companion
            java.lang.String r10 = r10.newServerKey()
            r0.L$0 = r2
            r0.J$0 = r8
            r0.label = r4
            java.lang.Object r10 = r2.setServerKeyIfMissing(r8, r10, r0)
            if (r10 != r1) goto L7a
            goto L84
        L7a:
            r0.L$0 = r6
            r0.label = r3
            java.lang.Object r10 = r2.getServerKey(r8, r0)
            if (r10 != r1) goto L85
        L84:
            return r1
        L85:
            java.lang.String r10 = (java.lang.String) r10
            if (r10 == 0) goto L90
            int r8 = r10.length()
            if (r8 <= 0) goto L90
            return r10
        L90:
            return r6
        */
        throw new UnsupportedOperationException("Method not decompiled: com.handwritingtotext.aitricker.data.db.FolderRepository.serverKeyForScan(long, Sp):java.lang.Object");
    }

    public final Object setServerKeyIfMissing(long j, String str, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        Object serverKeyIfMissing = this.folderDao.setServerKeyIfMissing(j, str, interfaceC0539Sp);
        return serverKeyIfMissing == EnumC0251Iq.a ? serverKeyIfMissing : C2381pu0.a;
    }

    /* JADX WARN: Code duplicated, block: B:24:0x0070  */
    /* JADX WARN: Code duplicated, block: B:30:0x008a A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:31:? A[LOOP:0: B:22:0x006a->B:31:?, LOOP_END, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:7:0x0013  */
    public final Object moveToTrash(List<Long> list, InterfaceC0539Sp<? super C2381pu0> interfaceC0539Sp) {
        AnonymousClass2 anonymousClass2;
        FolderRepository folderRepository;
        long j;
        Iterator it;
        AnonymousClass2 anonymousClass3;
        long j2;
        long jLongValue;
        ScanDao scanDao;
        if (interfaceC0539Sp instanceof AnonymousClass2) {
            anonymousClass2 = (AnonymousClass2) interfaceC0539Sp;
            int i = anonymousClass2.label;
            if ((i & Integer.MIN_VALUE) != 0) {
                anonymousClass2.label = i - Integer.MIN_VALUE;
            } else {
                anonymousClass2 = new AnonymousClass2(interfaceC0539Sp);
            }
        } else {
            anonymousClass2 = new AnonymousClass2(interfaceC0539Sp);
        }
        Object obj = anonymousClass2.result;
        EnumC0251Iq enumC0251Iq = EnumC0251Iq.a;
        int i2 = anonymousClass2.label;
        if (i2 == 0) {
            AbstractC2412q90.r(obj);
            long jCurrentTimeMillis = System.currentTimeMillis();
            FolderDao folderDao = this.folderDao;
            anonymousClass2.L$0 = this;
            anonymousClass2.L$1 = list;
            anonymousClass2.J$0 = jCurrentTimeMillis;
            anonymousClass2.label = 1;
            if (folderDao.softDeleteFolders(list, jCurrentTimeMillis, anonymousClass2) != enumC0251Iq) {
                folderRepository = this;
                j = jCurrentTimeMillis;
            }
            return enumC0251Iq;
        }
        if (i2 == 1) {
            j = anonymousClass2.J$0;
            list = (List) anonymousClass2.L$1;
            folderRepository = (FolderRepository) anonymousClass2.L$0;
            AbstractC2412q90.r(obj);
        } else {
            if (i2 != 2) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            j = anonymousClass2.J$0;
            it = (Iterator) anonymousClass2.L$1;
            folderRepository = (FolderRepository) anonymousClass2.L$0;
            AbstractC2412q90.r(obj);
        }
        anonymousClass3 = anonymousClass2;
        j2 = j;
        while (it.hasNext()) {
            jLongValue = ((Number) it.next()).longValue();
            scanDao = folderRepository.scanDao;
            anonymousClass3.L$0 = folderRepository;
            anonymousClass3.L$1 = it;
            anonymousClass3.J$0 = j2;
            anonymousClass3.label = 2;
            if (scanDao.softDeletePagesByFolder(jLongValue, j2, anonymousClass3) == enumC0251Iq) {
                return enumC0251Iq;
            }
        }
        return C2381pu0.a;
        it = list.iterator();
        anonymousClass3 = anonymousClass2;
        j2 = j;
        while (it.hasNext()) {
            jLongValue = ((Number) it.next()).longValue();
            scanDao = folderRepository.scanDao;
            anonymousClass3.L$0 = folderRepository;
            anonymousClass3.L$1 = it;
            anonymousClass3.J$0 = j2;
            anonymousClass3.label = 2;
            if (scanDao.softDeletePagesByFolder(jLongValue, j2, anonymousClass3) == enumC0251Iq) {
                return enumC0251Iq;
            }
        }
        return C2381pu0.a;
    }
}
