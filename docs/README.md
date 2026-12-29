# Java Presentation Package — Version 2 Group Specification

This folder contains the Java-only presentation materials for the Digital Printing Order and Costing System.

## Editable files

- `java-presentation-slides.pptx` — editable PowerPoint version of the 16-slide Java presentation. Text boxes, cards, code blocks, diagrams, and shapes are native PowerPoint elements that can be moved and edited.
- `java-presentation-script.docx` — editable Word version of the six-person reporting script.
- `java-project-faq.docx` — editable Word version of the concise 46-question FAQ/preparation document.
- `java-project-faq.md` — plain-text Markdown source of the concise FAQ.
- `java-presentation-script.md` — plain-text Markdown source of the script.

## Question-and-answer preparation

- `java-project-faq.md` / `java-project-faq.docx` — concise 46-question quick-review FAQ for the most likely program questions.
- `comprehensive-qa/` — full 130-question defense-preparation guide, including deeper “why was it designed that way?” and “what if we remove/change this?” questions. It is provided in editable Markdown/DOCX plus printable PDF/HTML formats.

## Exact reference files

- `java-presentation-slides-reference.pdf` — exact generated PDF reference deck.
- `java-presentation-slides-reference.html` — original HTML source used to render the reference PDF/images.
- `source-photos/` — exact PNG renders of all 16 reference slides.

## Documentation

- `source-photos/README.md` — explains the exact slide images.
- `elements/slide-element-inventory.md` — explains what elements inside the PPTX are editable and how the slides are structured.
- `elements/generate_editable_pptx.py` — reproducible generator used to build the editable PPTX.
- `elements/markdown_to_docx.py` — small reusable Markdown-to-DOCX converter used for the script and FAQ documents.

## Important distinction

The `.pptx` is designed for editing and rearranging. Because it is recreated using native PowerPoint shapes, it may not be pixel-identical to the reference PDF. Use the PNGs in `source-photos/` if you need the exact original visual appearance.
