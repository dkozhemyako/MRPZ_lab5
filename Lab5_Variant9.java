import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Lab5_Variant9 {

  
    interface RecordSearch {
        boolean matches(InformationCarrier.StructureElement element, InformationCarrier.Record record);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter information carrier data.");

        String carrierName = readNonEmpty(sc, "Carrier name: ");
        InformationCarrier carrier = new InformationCarrier(carrierName);

        int n = readInt(sc, "Number of structure elements (>=5): ", 5, 100);

        System.out.println("Enter elements (catalog/subcatalog) and their records.");

        for (int i = 0; i < n; i++) {
            System.out.println("\nElement " + (i + 1) + ":");

            String elementName = readNonEmpty(sc, "Element name: ");
            int typeChoice = readInt(sc, "Type (1=CATALOG, 2=SUBCATALOG): ", 1, 2);
            InformationCarrier.ElementType type =
                    (typeChoice == 1) ? InformationCarrier.ElementType.CATALOG : InformationCarrier.ElementType.SUBCATALOG;

            InformationCarrier.StructureElement el = carrier.addElement(elementName, type);

            int r = readInt(sc, "Number of records for this element: ", 0, 100);

            for (int j = 0; j < r; j++) {
                System.out.println("  Record " + (j + 1) + ":");
                String title = readNonEmpty(sc, "    Title: ");
                String note = readNonEmpty(sc, "    Note: ");

                InformationCarrier.Record rec = new InformationCarrier.Record(title, note);
                el.addRecord(rec);
            }
        }

        System.out.println("\nDATA TABLE:");
        printCarrierTable(carrier);

        System.out.println("\nSEARCH:");
        String keyword = readNonEmpty(sc, "Enter keyword (search in title or note): ");

        RecordSearch search = new RecordSearch() {
            @Override
            public boolean matches(InformationCarrier.StructureElement element, InformationCarrier.Record record) {
                String k = keyword.toLowerCase();
                return record.getTitle().toLowerCase().contains(k) || record.getNote().toLowerCase().contains(k);
            }
        };

        List<SearchHit> hits = findRecords(carrier, search);

        if (hits.isEmpty()) {
            System.out.println("No data found for given search criteria.");
        } else {
            System.out.println("\nSEARCH RESULT TABLE:");
            printSearchTable(hits);
        }

        sc.close();
    }

    private static void printCarrierTable(InformationCarrier carrier) {
        class TablePrinter {
            void print() {
                System.out.println("Carrier: " + carrier.getName());
                System.out.printf("%-4s %-12s %-25s %-8s%n", "#", "Type", "ElementName", "Records");
                System.out.println("--------------------------------------------------------------");

                int idx = 1;
                for (InformationCarrier.StructureElement el : carrier.getElements()) {
                    System.out.printf("%-4d %-12s %-25s %-8d%n",
                            idx++,
                            el.getType(),
                            el.getElementName(),
                            el.getRecords().size()
                    );
                }

                System.out.println("\nRecords (by element):");
                for (InformationCarrier.StructureElement el : carrier.getElements()) {
                    System.out.println("\n[" + el.getType() + "] " + el.getElementName());
                    if (el.getRecords().isEmpty()) {
                        System.out.println("(no records)");
                        continue;
                    }
                    System.out.printf("  %-3s %-25s %-30s%n", "#", "Title", "Note");
                    System.out.println("  --------------------------------------------------------------");
                    int r = 1;
                    for (InformationCarrier.Record rec : el.getRecords()) {
                        System.out.printf("  %-3d %-25s %-30s%n", r++, rec.getTitle(), rec.getNote());
                    }
                }
            }
        }

        new TablePrinter().print();
    }

    private static class SearchHit {
        final String elementName;
        final InformationCarrier.ElementType type;
        final String title;
        final String note;

        SearchHit(String elementName, InformationCarrier.ElementType type, String title, String note) {
            this.elementName = elementName;
            this.type = type;
            this.title = title;
            this.note = note;
        }
    }

    private static List<SearchHit> findRecords(InformationCarrier carrier, RecordSearch search) {
        List<SearchHit> res = new ArrayList<>();

        for (InformationCarrier.StructureElement el : carrier.getElements()) {
            for (InformationCarrier.Record rec : el.getRecords()) {
                if (search.matches(el, rec)) {
                    res.add(new SearchHit(el.getElementName(), el.getType(), rec.getTitle(), rec.getNote()));
                }
            }
        }

        return res;
    }

    private static void printSearchTable(List<SearchHit> hits) {
        System.out.printf("%-12s %-25s %-25s %-30s%n", "Type", "ElementName", "Title", "Note");
        System.out.println("-------------------------------------------------------------------------------");
        for (SearchHit h : hits) {
            System.out.printf("%-12s %-25s %-25s %-30s%n",
                    h.type, h.elementName, h.title, h.note
            );
        }
    }

    private static String readNonEmpty(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Error: empty value. Try again.");
        }
    }

    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(line);
                if (v < min || v > max) {
                    System.out.println("Error: value must be in [" + min + ", " + max + "]. Try again.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Error: not an integer. Try again.");
            }
        }
    }
}