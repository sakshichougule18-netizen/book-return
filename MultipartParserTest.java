package com.bookexchange;

import com.bookexchange.util.MultipartParser;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class MultipartParserTest {

    @Test
    void parsesTextFieldsAndBinaryImage() throws Exception {
        String boundary = "----TestBoundary123";
        byte[] fakePng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3, 4};

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write("Content-Disposition: form-data; name=\"title\"\r\n\r\n".getBytes(StandardCharsets.UTF_8));
        out.write("Computer Networks\r\n".getBytes(StandardCharsets.UTF_8));

        out.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write("Content-Disposition: form-data; name=\"image\"; filename=\"cover.png\"\r\n".getBytes(StandardCharsets.UTF_8));
        out.write("Content-Type: image/png\r\n\r\n".getBytes(StandardCharsets.UTF_8));
        out.write(fakePng);
        out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.ISO_8859_1));

        MultipartParser.FormData form = MultipartParser.parse(out.toByteArray(), boundary);
        assertEquals("Computer Networks", form.getField("title"));
        MultipartParser.UploadedFile file = form.getFile("image");
        assertNotNull(file);
        assertEquals("cover.png", file.fileName());
        assertArrayEquals(fakePng, file.data());
    }
}
