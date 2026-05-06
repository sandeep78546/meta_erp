package uk.co.metaenterprices.api.application;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.logging.Level;
import java.util.logging.Logger;

public class JsonComparatorServiceTest {

//    String newJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Shelby\",\"color\":\"green\"}]}";

    @Test
    public void shouldBeEqual() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void shouldBeEqualWithArrayElementsInDifferentOrder() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Shelby\",\"color\":\"grey\"},{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void shouldShowAgeDifference() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":23,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[{\"newValue\":23,\"field\":\"age\",\"oldValue\":25}]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void shouldShowAddressNumberDifference() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":34},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[{\"newValue\":34,\"field\":\"address.number\",\"oldValue\":123}]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void shouldShowAgeAndAddressNumberDifferences() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":23,\"address\":{\"street\":\"First Street\",\"number\":34},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[{\"newValue\":34,\"field\":\"address.number\",\"oldValue\":123},{\"newValue\":23,\"field\":\"age\",\"oldValue\":25}]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void shouldShowAgeAndAddressNumberDifferencesInElementInsideElement() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123,\"country\":{\"name\":\"Brasil\"}},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123,\"country\":{\"name\":\"Russia\"}},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[{\"newValue\":\"Russia\",\"field\":\"address.country.name\",\"oldValue\":\"Brasil\"}]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void shouldShowArrayElementDifference() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"green\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[{\"newValue\":\"green\",\"field\":\"cars.color\",\"oldValue\":\"grey\"}]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void shouldShowAgeAndAddressNumberAndArrayElementDifferences() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":23,\"address\":{\"street\":\"First Street\",\"number\":56},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"green\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[{\"newValue\":\"green\",\"field\":\"cars.color\",\"oldValue\":\"grey\"},{\"newValue\":56,\"field\":\"address.number\",\"oldValue\":123},{\"newValue\":23,\"field\":\"age\",\"oldValue\":25}]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void shouldShowArrayElementRemoval() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[{\"newValue\":\"\",\"field\":\"cars\",\"oldValue\":\"{\\\"color\\\":\\\"white\\\",\\\"model\\\":\\\"Corola\\\"}\"}]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void shouldShowArrayElementAddition() {
        JsonComparatorService jsonComparator = new JsonComparatorService();
        String oldJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        String newJson = "{\"name\":\"Marcio Barroso\",\"age\":25,\"address\":{\"street\":\"First Street\",\"number\":123},\"cars\":[{\"model\":\"Corola\",\"color\":\"white\"},{\"model\":\"Camaro\",\"color\":\"black\"},{\"model\":\"Shelby\",\"color\":\"grey\"}]}";
        try {
            String  s = jsonComparator.compare(oldJson, newJson);
            Logger logger = Logger.getLogger(JsonComparatorService.class.getName());
            logger.log(Level.INFO, "JSON: " + s);
            Assertions.assertTrue(jsonComparator.compare(oldJson, newJson).equals("[{\"newValue\":\"{\\\"color\\\":\\\"white\\\",\\\"model\\\":\\\"Corola\\\"}\",\"field\":\"cars\",\"oldValue\":\"\"}]"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}
