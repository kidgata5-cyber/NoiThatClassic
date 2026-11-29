package vn.classic.service;

import jakarta.servlet.http.Part;
import javax.imageio.ImageIO;
import javax.imageio.stream.ImageInputStream;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Chức năng: kiểm tra, lưu và đọc ảnh sản phẩm. */
public final class MediaService {
    private MediaService() {}
    private static Path directory() throws IOException {
        Path directory=Path.of(System.getProperty("catalina.base",System.getProperty("java.io.tmpdir")),"classic-uploads").toAbsolutePath().normalize();
        Files.createDirectories(directory);
        return directory;
    }

    public static String save(Part part) throws IOException {
        if(part==null||part.getSize()==0)return null;
        if(part.getSize()>8*1024*1024)throw new IllegalArgumentException("Ảnh tối đa 8 MB.");
        byte[] bytes;
        try(InputStream in=part.getInputStream()){bytes=in.readNBytes(8*1024*1024+1);}
        if(bytes.length>8*1024*1024)throw new IllegalArgumentException("Ảnh tối đa 8 MB.");
        String extension;
        try(ImageInputStream image=ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))){
            var readers=ImageIO.getImageReaders(image);
            if(!readers.hasNext())throw new IllegalArgumentException("Chọn ảnh JPG hoặc PNG hợp lệ.");
            var reader=readers.next();
            try {
                reader.setInput(image);
                String format=reader.getFormatName().toLowerCase(Locale.ROOT);
                if(!Set.of("jpeg","jpg","png").contains(format))throw new IllegalArgumentException("Chỉ nhận ảnh JPG hoặc PNG.");
                if(reader.getWidth(0)>10000||reader.getHeight(0)>10000)throw new IllegalArgumentException("Ảnh tối đa 10000 × 10000 pixel.");
                extension=format.equals("png")?"png":"jpg";
            } finally {reader.dispose();}
        }
        String filename="upload-"+UUID.randomUUID()+"."+extension;
        Files.write(directory().resolve(filename),bytes,StandardOpenOption.CREATE_NEW);
        return filename;
    }

    public static Path resolve(String name) throws IOException {
        if(!name.matches("upload-[a-f0-9-]{36}\\.(jpg|png)"))return null;
        Path dir=directory();
        Path file=dir.resolve(name).normalize();
        return file.getParent().equals(dir)&&Files.isRegularFile(file)&&!Files.isSymbolicLink(file)?file:null;
    }

    public static void discard(String name) {
        try{Path file=resolve(name);if(file!=null)Files.deleteIfExists(file);}
        catch(IOException ignored){/* Orphan images can be removed during storage maintenance. */}
    }
}
