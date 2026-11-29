package com.handwritingtotext.aitricker.data.db;

import defpackage.AbstractC0571Ts;
import defpackage.AbstractC1941le0;
import defpackage.Um0;
import defpackage.ZV;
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
public abstract class AppDatabase extends AbstractC1941le0 {
    public static final int $stable = 0;
    public static final Companion Companion = new Companion(null);
    private static final ZV MIGRATION_1_2 = new ZV() { // from class: com.handwritingtotext.aitricker.data.db.AppDatabase$Companion$MIGRATION_1_2$1
        @Override // defpackage.ZV
        public void migrate(Um0 um0) {
            um0.r("ALTER TABLE scans ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0");
            um0.r("ALTER TABLE scans ADD COLUMN deletedAt INTEGER");
        }
    };
    private static final ZV MIGRATION_2_3 = new ZV() { // from class: com.handwritingtotext.aitricker.data.db.AppDatabase$Companion$MIGRATION_2_3$1
        @Override // defpackage.ZV
        public void migrate(Um0 um0) {
            um0.r("CREATE TABLE IF NOT EXISTS folders (\n    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,\n    name TEXT NOT NULL,\n    createdAt INTEGER NOT NULL,\n    isDeleted INTEGER NOT NULL DEFAULT 0,\n    deletedAt INTEGER\n)");
            um0.r("ALTER TABLE scans ADD COLUMN folderId INTEGER");
            um0.r("ALTER TABLE scans ADD COLUMN pageOrder INTEGER NOT NULL DEFAULT 0");
            um0.r("CREATE INDEX IF NOT EXISTS index_scans_folderId ON scans(folderId)");
        }
    };
    private static final ZV MIGRATION_3_4 = new ZV() { // from class: com.handwritingtotext.aitricker.data.db.AppDatabase$Companion$MIGRATION_3_4$1
        @Override // defpackage.ZV
        public void migrate(Um0 um0) {
            um0.r("ALTER TABLE folders ADD COLUMN serverKey TEXT NOT NULL DEFAULT ''");
            um0.r("UPDATE folders SET serverKey = lower(hex(randomblob(16))) WHERE serverKey = ''");
        }
    };
    private static final ZV MIGRATION_4_5 = new ZV() { // from class: com.handwritingtotext.aitricker.data.db.AppDatabase$Companion$MIGRATION_4_5$1
        @Override // defpackage.ZV
        public void migrate(Um0 um0) {
            um0.r("ALTER TABLE folders ADD COLUMN pool TEXT NOT NULL DEFAULT 'batch'");
        }
    };

    @Metadata
    public static final class Companion {
        public /* synthetic */ Companion(AbstractC0571Ts abstractC0571Ts) {
            this();
        }

        public final ZV getMIGRATION_1_2() {
            return AppDatabase.MIGRATION_1_2;
        }

        public final ZV getMIGRATION_2_3() {
            return AppDatabase.MIGRATION_2_3;
        }

        public final ZV getMIGRATION_3_4() {
            return AppDatabase.MIGRATION_3_4;
        }

        public final ZV getMIGRATION_4_5() {
            return AppDatabase.MIGRATION_4_5;
        }

        private Companion() {
        }
    }

    public abstract FolderDao folderDao();

    public abstract ScanDao scanDao();
}
