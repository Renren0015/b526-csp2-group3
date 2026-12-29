# Editable Element Inventory

The file `../java-presentation-slides.pptx` is a native editable PowerPoint recreation of the Java-only presentation. It does **not** use flattened slide screenshots as the main slide content.

## What is editable

Most visual items are independently editable native PowerPoint elements:

- title and eyebrow text boxes;
- speaker badges;
- footer text;
- rounded rectangle cards;
- code blocks;
- process/pipeline boxes;
- flow-step cards;
- formula/example bands;
- ERD entity boxes and connector lines;
- use-case actor shapes, ellipses, boundary, and connector lines;
- scope/limitations cards;
- conclusion/team chips.

You can select, move, resize, recolor, or edit these elements in PowerPoint, Keynote, or compatible presentation software.

## Slide-by-slide structure

| Slide | Main editable elements |
|---:|---|
| 1 | Title, technology chips, six presenter cards, process pipeline, scope note |
| 2 | Purpose cards, order-flow card, status cards, process steps |
| 3 | Three architecture tier boxes, wiring code block, explanation card, layer-pattern cards |
| 4 | ERD entity boxes, editable connector lines, relationship note |
| 5 | Use-case system boundary, actor shapes, use-case ellipses, connector lines |
| 6 | Sample output code block, sample order card, account card, demo steps |
| 7 | Order model code block, OrderView input code block, explanation cue, process steps |
| 8 | Order computation code block, transaction code block, formula cards, numeric example band |
| 9 | Report SQL code block, Java computation block, explanation card, report pipeline |
| 10 | ReportView code block, sample output block, formula/example band |
| 11 | Login code block, registration validation block, security card, login flow steps |
| 12 | Service model code block, price computation block, example card, catalog mini-output |
| 13 | Payment validation code block, protection rules card, SQL insert block, payment flow steps |
| 14 | Customer validation code block, SQL block, operations card, lifecycle steps |
| 15 | Scope card, limitations card, possible upgrade cards, answering tip |
| 16 | Conclusion bullets, bonus note, quote card, team chips, closing text |

## Design note

The PPTX layout is intentionally editable. It closely follows the reference deck, but exact pixel positioning may differ slightly because PowerPoint shapes and HTML/CSS rendering are different technologies.

For exact visual references, use:

```text
../source-photos/slide01.png ... slide16.png
```

## Editing recommendations

- Keep the aspect ratio at 16:9.
- Use consistent fonts: Arial for normal text and Menlo/Consolas for code.
- If moving grouped diagram elements, select connectors together with their related boxes.
- Before presenting, open the PPTX on the actual presentation computer and check font substitution.


## Reproducibility scripts

This folder also preserves the local generation scripts:

- `generate_editable_pptx.py` — recreates `../java-presentation-slides.pptx` using `python-pptx`.
- `markdown_to_docx.py` — converts the Markdown script/FAQ sources into editable Word `.docx` files using `python-docx`.

These scripts are included for maintenance/reproducibility. You do not need to run them to use the already-generated presentation files.
