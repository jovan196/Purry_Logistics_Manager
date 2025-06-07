// package com.labpro.datastore;

// import org.w3c.dom.*;
// import org.xml.sax.SAXException;

// import javax.xml.parsers.DocumentBuilder;
// import javax.xml.parsers.DocumentBuilderFactory;
// import javax.xml.parsers.ParserConfigurationException;
// import javax.xml.transform.Transformer;
// import javax.xml.transform.TransformerFactory;
// import javax.xml.transform.dom.DOMSource;
// import javax.xml.transform.stream.StreamResult;
// import java.io.*;
// import java.nio.file.Files;
// import java.nio.file.Paths;
// import java.util.ArrayList;
// import java.util.List;
// import java.lang.reflect.Field;

// /**
//  * XML implementation of DataStoreAdapter.
//  * Follows the existing DataStoreAdapter interface contract.
//  */
// public class XMLDataStoreAdapter implements DataStoreAdapter {

//     @Override
//     public <T> void saveList(String path, List<T> data, Class<T[]> clazz) {
//         try {
//             // Create parent directories if they don't exist
//             File file = new File(path);
//             file.getParentFile().mkdirs();

//             DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
//             DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
//             Document doc = docBuilder.newDocument();

//             // Root element
//             Element rootElement = doc.createElement("data");
//             doc.appendChild(rootElement);

//             // Add items
//             for (T item : data) {
//                 Element itemElement = doc.createElement("item");
//                 objectToXml(doc, itemElement, item);
//                 rootElement.appendChild(itemElement);
//             }

//             // Write to file
//             TransformerFactory transformerFactory = TransformerFactory.newInstance();
//             Transformer transformer = transformerFactory.newTransformer();
//             transformer.setOutputProperty(javax.xml.transform.OutputKeys.INDENT, "yes");
//             DOMSource source = new DOMSource(doc);
//             StreamResult result = new StreamResult(new File(path));
//             transformer.transform(source, result);

//         } catch (Exception e) {
//             System.err.println("Failed to save XML data to " + path + ": " + e.getMessage());
//             e.printStackTrace();
//         }
//     }

//     @Override
//     public <T> List<T> loadList(String path, Class<T[]> clazz) {
//         List<T> result = new ArrayList<>();
        
//         try {
//             File file = new File(path);
//             if (!file.exists()) {
//                 return result; // Return empty list if file doesn't exist
//             }

//             DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
//             DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
//             Document doc = docBuilder.parse(file);
//             doc.getDocumentElement().normalize();

//             NodeList itemNodes = doc.getElementsByTagName("item");
//             Class<T> itemClass = clazz.getComponentType();

//             for (int i = 0; i < itemNodes.getLength(); i++) {
//                 Node itemNode = itemNodes.item(i);
//                 if (itemNode.getNodeType() == Node.ELEMENT_NODE) {
//                     Element itemElement = (Element) itemNode;
//                     T item = xmlToObject(itemElement, itemClass);
//                     if (item != null) {
//                         result.add(item);
//                     }
//                 }
//             }

//         } catch (Exception e) {
//             System.err.println("Failed to load XML data from " + path + ": " + e.getMessage());
//             e.printStackTrace();
//         }

//         return result;
//     }

//     @Override
//     public <T> void save(String path, T data, Class<T> clazz) {
//         List<T> list = new ArrayList<>();
//         list.add(data);
//         saveList(path, list, (Class<T[]>) java.lang.reflect.Array.newInstance(clazz, 0).getClass());
//     }

//     @Override
//     public <T> T load(String path, Class<T> clazz) {
//         List<T> list = loadList(path, (Class<T[]>) java.lang.reflect.Array.newInstance(clazz, 0).getClass());
//         return list.isEmpty() ? null : list.get(0);
//     }

//     /**
//      * Convert object to XML elements using reflection
//      */
//     private void objectToXml(Document doc, Element parent, Object obj) {
//         if (obj == null) return;

//         Class<?> clazz = obj.getClass();
//         Field[] fields = clazz.getDeclaredFields();

//         for (Field field : fields) {
//             try {
//                 field.setAccessible(true);
//                 Object value = field.get(obj);
                
//                 if (value != null) {
//                     Element fieldElement = doc.createElement(field.getName());
                    
//                     if (isPrimitiveOrWrapper(value.getClass()) || value instanceof String) {
//                         fieldElement.setTextContent(value.toString());
//                     } else if (value instanceof java.time.LocalDate) {
//                         fieldElement.setTextContent(value.toString());
//                     } else if (value instanceof Enum) {
//                         fieldElement.setTextContent(((Enum<?>) value).name());
//                     } else {
//                         // For complex objects, recursively convert
//                         objectToXml(doc, fieldElement, value);
//                     }
                    
//                     parent.appendChild(fieldElement);
//                 }
//             } catch (IllegalAccessException e) {
//                 System.err.println("Failed to access field " + field.getName() + ": " + e.getMessage());
//             }
//         }
//     }

//     /**
//      * Convert XML element to object using reflection
//      */
//     private <T> T xmlToObject(Element element, Class<T> clazz) {
//         try {
//             T instance = clazz.getDeclaredConstructor().newInstance();
//             Field[] fields = clazz.getDeclaredFields();

//             for (Field field : fields) {
//                 field.setAccessible(true);
//                 NodeList fieldNodes = element.getElementsByTagName(field.getName());
                
//                 if (fieldNodes.getLength() > 0) {
//                     Element fieldElement = (Element) fieldNodes.item(0);
//                     String textContent = fieldElement.getTextContent();
                    
//                     Object value = convertStringToFieldType(textContent, field.getType());
//                     if (value != null) {
//                         field.set(instance, value);
//                     }
//                 }
//             }

//             return instance;
//         } catch (Exception e) {
//             System.err.println("Failed to create object from XML: " + e.getMessage());
//             return null;
//         }
//     }

//     /**
//      * Convert string value to appropriate field type
//      */
//     private Object convertStringToFieldType(String value, Class<?> fieldType) {
//         if (value == null || value.trim().isEmpty()) {
//             return null;
//         }

//         try {
//             if (fieldType == String.class) {
//                 return value;
//             } else if (fieldType == int.class || fieldType == Integer.class) {
//                 return Integer.parseInt(value);
//             } else if (fieldType == double.class || fieldType == Double.class) {
//                 return Double.parseDouble(value);
//             } else if (fieldType == boolean.class || fieldType == Boolean.class) {
//                 return Boolean.parseBoolean(value);
//             } else if (fieldType == long.class || fieldType == Long.class) {
//                 return Long.parseLong(value);
//             } else if (fieldType == float.class || fieldType == Float.class) {
//                 return Float.parseFloat(value);
//             } else if (fieldType == java.time.LocalDate.class) {
//                 return java.time.LocalDate.parse(value);
//             } else if (fieldType.isEnum()) {
//                 return Enum.valueOf((Class<Enum>) fieldType, value);
//             }
//         } catch (Exception e) {
//             System.err.println("Failed to convert value '" + value + "' to type " + fieldType.getSimpleName());
//         }

//         return null;
//     }

//     /**
//      * Check if class is primitive or wrapper type
//      */
//     private boolean isPrimitiveOrWrapper(Class<?> clazz) {
//         return clazz.isPrimitive() ||
//                clazz == Integer.class ||
//                clazz == Double.class ||
//                clazz == Boolean.class ||
//                clazz == Long.class ||
//                clazz == Float.class ||
//                clazz == Short.class ||
//                clazz == Byte.class ||
//                clazz == Character.class;
//     }
// }
