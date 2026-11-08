import React, { ReactNode, useRef } from "react";
import { Button, Box } from "@mui/material";
import { jsPDF } from "jspdf";
import html2canvas from "html2canvas";

interface PdfExporterProps {
    children: ReactNode; // Component to render inside
    fileName?: string; // Optional filename for the PDF
    buttonLabel?: string; // Optional button label
}

const PdfExporter: React.FC<PdfExporterProps> = ({
    children,
    fileName = "document.pdf",
    buttonLabel = "Download as PDF"
}) => {
    const componentRef = useRef<HTMLDivElement>(null);

    const handleDownloadPdf = async () => {
        if (componentRef.current) {
            const element = componentRef.current;

            // Capture the component with html2canvas
            const canvas = await html2canvas(element, {
                scale: 2, // Improves quality
                useCORS: true, // Handles cross-origin images
            });

            const imgData = canvas.toDataURL("image/png");

            // Create a new PDF document
            const pdf = new jsPDF({
                orientation: "portrait",
                unit: "mm",
                format: "a4",
            });

            // Calculate image dimensions for A4 size
            const pdfWidth = 210; // A4 width in mm
            const pdfHeight = (canvas.height * pdfWidth) / canvas.width;

            // Add image to PDF
            pdf.addImage(imgData, "PNG", 0, 0, pdfWidth, pdfHeight);

            // Save the PDF with the specified filename
            pdf.save(fileName);
        }
    };

    return (
        <Box>
            {/* Wrapper for the content to be exported */}
            <Box ref={componentRef}>
                {children}
            </Box>

            {/* Download Button */}
            <Box textAlign="center" marginTop={2}>
                <Button variant="contained" color="primary" onClick={handleDownloadPdf}>
                    {buttonLabel}
                </Button>
            </Box>
        </Box>
    );
};

export default PdfExporter;
