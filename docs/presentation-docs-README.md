# Version 2 Finished Solution — Shared Documentation

This folder contains presentation and verification documents. Use the Java-only presentation files for the main capstone code presentation. The original combined Java + web deck is retained as a reference and for explaining the bonus web prototype.

## Java-only presentation files — recommended for the code presentation

- `java-presentation-script.md` — short six-person speaking script focused on the Java console implementation
- `java-presentation-slides.pdf` — generated Java-only PDF presentation slides
- `java-presentation-slides.html` — editable HTML source used to generate the Java-only PDF

## Original combined Java + web presentation files

- `presentation-reporting-script.md` — suggested speaking script for the group presentation
- `capstone2-presentation-slides.pdf` — generated PDF presentation slides
- `capstone2-presentation-slides.html` — editable HTML source used to generate the PDF
- `sample-program-run.md` — summary of verified sample runs
- `raw-captures/java-sample-run.txt` — captured Java console output
- `raw-captures/web-sample-run.txt` — captured web verification output

## Notes

- The Java console project also has detailed design documents inside `java-console-app/docs/`.
- The web application has usage instructions inside `web-app/README.md`.
- Start XAMPP MySQL before demonstrating the Java application.
- The web application uses SQLite and PHP's built-in server, so XAMPP Apache/MySQL are not required for the web demo.

## Regenerating the PDF

The presentation PDF was generated locally from the editable HTML source using Google Chrome in headless mode:

```bash
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" \
  --headless \
  --disable-gpu \
  --no-pdf-header-footer \
  --print-to-pdf="/Users/berabear/Documents/Capstone_Projects/capstone_2/version2-group-specification/finished-solution/docs/capstone2-presentation-slides.pdf" \
  "file:///Users/berabear/Documents/Capstone_Projects/capstone_2/version2-group-specification/finished-solution/docs/capstone2-presentation-slides.html"
```

If the group edits the HTML source, run that command again to regenerate the PDF.

## Regenerating the Java-only PDF

```bash
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" \
  --headless \
  --disable-gpu \
  --no-pdf-header-footer \
  --print-to-pdf="/Users/berabear/Documents/Capstone_Projects/capstone_2/version2-group-specification/finished-solution/java-console-app/docs/java-presentation-slides.pdf" \
  "file:///Users/berabear/Documents/Capstone_Projects/capstone_2/version2-group-specification/finished-solution/java-console-app/docs/java-presentation-slides.html"
```

The same Java-only files are also copied into `java-console-app/docs/` so they stay packaged with the console project.
