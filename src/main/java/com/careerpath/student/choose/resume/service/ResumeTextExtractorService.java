package com.careerpath.student.choose.resume.service;

import java.io.File;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

@Service
public class ResumeTextExtractorService {

    public String extractText(String filePath) {

        try {

            PDDocument document =
                    Loader.loadPDF(new File(filePath));

            PDFTextStripper stripper =
                    new PDFTextStripper();

            String text =
                    stripper.getText(document);

            document.close();

            return text;

        } catch (Exception e) {

            e.printStackTrace();

            return "";
        }
    }
}