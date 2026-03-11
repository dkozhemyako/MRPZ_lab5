import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InformationCarrier {

    private final String name;                          
    private final List<StructureElement> elements;      // елементи структури

    public InformationCarrier(String name) {
        this.name = name;
        this.elements = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public List<StructureElement> getElements() {
        return Collections.unmodifiableList(elements);
    }

    public StructureElement addElement(String elementName, ElementType type) {
        StructureElement el = new StructureElement(elementName, type); 
        elements.add(el);
        return el;
    }

    public enum ElementType {
        CATALOG, SUBCATALOG
    }

    public class StructureElement {
        private final String elementName;
        private final ElementType type;
        private final List<Record> records;

        private StructureElement(String elementName, ElementType type) {
            this.elementName = elementName;
            this.type = type;
            this.records = new ArrayList<>();
        }

        public String getElementName() {
            return elementName;
        }

        public ElementType getType() {
            return type;
        }

        public List<Record> getRecords() {
            return Collections.unmodifiableList(records);
        }

        public void addRecord(Record record) {
            records.add(record);
        }

        public String getCarrierName() {
            return InformationCarrier.this.name;
        }
    }

    public static class Record {
        private final String title;    
        private final String note; 

        public Record(String title, String note) {
            this.title = title;
            this.note = note;
        }

        public String getTitle() {
            return title;
        }

        public String getNote() {
            return note;
        }
    }
}