package io.github.wszqkzqk.pvzportable;

import java.io.*;
import java.util.zip.*;

final class BundledGame {
    static boolean install(String apkPath, File dir) throws IOException {
        return unpack(apkPath,dir,true);
    }
    static boolean overlay(String apkPath, File dir) throws IOException {
        return unpack(apkPath,dir,false);
    }
    static boolean unpack(String apkPath, File dir, boolean base) throws IOException {
        try (ZipFile apk = new ZipFile(apkPath)) {
            ZipEntry pack = apk.getEntry("assets/game/main.pak");
            if (base && pack == null) return false;
            if (dir == null) throw new IOException("Storage unavailable");
            File props = new File(dir, "properties");
            if (!props.isDirectory() && !props.mkdirs()) throw new IOException("Cannot create properties");
            int count = 0;
            java.util.Enumeration<? extends ZipEntry> files = apk.entries();
            String prefix = "assets/game/properties/";
            while (files.hasMoreElements()) {
                ZipEntry entry = files.nextElement();
                if (entry.isDirectory() || !entry.getName().startsWith(prefix)) continue;
                String name = entry.getName().substring(prefix.length());
                if (name.isEmpty() || name.startsWith(".") || name.contains("/") || name.contains("\\")) continue;
                copy(apk, entry, new File(props, name));
                count++;
            }
            if (count == 0) throw new IOException("Missing properties");
            if (base) copy(apk, pack, new File(dir, "main.pak"));
            return true;
        }
    }

    private static void copy(ZipFile apk, ZipEntry entry, File dest) throws IOException {
        File tmp = new File(dest.getParentFile(), dest.getName() + ".partial");
        try {
            CRC32 crc = new CRC32();
            try (InputStream in = apk.getInputStream(entry);
                 FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buffer = new byte[65536];
                int n;
                while ((n = in.read(buffer)) != -1) {
                    out.write(buffer, 0, n);
                    crc.update(buffer, 0, n);
                }
            }
            if (tmp.length() != entry.getSize() || crc.getValue() != entry.getCrc())
                throw new IOException("Incomplete " + dest.getName());
            if (!tmp.renameTo(dest)) throw new IOException("Cannot install " + dest.getName());
        } finally {
            tmp.delete();
        }
    }
}
