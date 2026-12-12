package com.example.employee.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.InputStreamResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

import org.springframework.ai.reader.pdf.PagePdfDocumentReader;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.swing.text.Document;

@Service
public class PdfIngestionService {

    private final VectorStore vectorStore; 

    public PdfIngestionService(
    		VectorStore vectorStore
            ) {
        this.vectorStore = vectorStore;
    }

    public int ingestCompanyPolicyPdf(MultipartFile file, String policyCategory) throws Exception {
    	// 1. Extract pages as Spring AI Documents
    	
    	PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(new InputStreamResource(file.getInputStream()));
        List<org.springframework.ai.document.Document> rawDocs =pdfReader.read();
        
        //2. attach metadata for filtering and source citations
        String fileName = file.getOriginalFilename();
        rawDocs.forEach(doc -> {
        	doc.getMetadata().put("category", fileName);
        	((Document) doc.getMetadata()).putProperty("file_name", fileName);
        });
        
        // 3. split into token-sized chunks and embed + store in postgreSQL pgvector
        TokenTextSplitter splitter = TokenTextSplitter.builder().build();
        List<org.springframework.ai.document.Document> chunks = splitter.apply(rawDocs);
        
        vectorStore.add(chunks); //calls gemini embeddingmodel and insert postgreSQL automatically
        return chunks.size();    
    }
}