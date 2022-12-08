import org.w3c.dom.Document;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Public class to retrieve office information
public class officeInfo {

    // Public method to load the office information in an element
    public static Element office(String start, String end, Connection connection) {

        Statement statement = null;
        ResultSet officeResultSet = null;
        String customerName;
        String sAddress;
        String sCity;
        String sRegion;
        String sPostalCode;
        String sCountry;
        Document dom;
        Element officeList;

        try {

            // Creating a statement
            statement = connection.createStatement();

            // Query to retrieve the office information in the given period
            final String query3 =
                    "SELECT\n" +
                            "s.officeName,\n" +
                            "s.Address,\n" +
                            "s.City,\n" +
                            "s.Region,\n" +
                            "s.PostalCode,\n" +
                            "s.Country,\n" +
                            "SUM(od.Quantity) AS ProductsSold,\n" +
                            "SUM(od.UnitPrice * od.Quantity - od.Discount) AS TotalDollarValue\n" +
                            "FROM suppliers AS s, products AS p, orderdetails AS od, orders AS o\n" +
                            "WHERE\n" +
                            "s.SupplierID = p.SupplierID AND\n" +
                            "p.ProductID = od.ProductID AND\n" +
                            "o.OrderID = od.OrderID AND\n" +
                            "o.OrderDate BETWEEN '" + start + "' AND '" + end +
                            "' GROUP BY s.SupplierID\n" +
                            "ORDER BY s.CustomerName;";

            // Storing the result in officeResultSet
            officeResultSet = statement.executeQuery(query3);
            // Instance of a DocumentBuilderFactory
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            try {
                // Using DocumentBuilderFactory to get an instance of DocumentBuilder
                DocumentBuilder db = dbf.newDocumentBuilder();
                // Creating an instance of DOM
                dom = db.newDocument();
                // Creating the root element for this document as officeList
                officeList = dom.createElement("office_list");
                // Iterating through the result set
                while (officeResultSet.next()) {
                    // Storing the customerName
                    customerName = officeResultSet.getString("CustomerName");
                    Element sn = dom.createElement("office_name");
                    // Performing check on the data read
                    if (customerName == null || customerName.isEmpty()) {
                        sn.appendChild(dom.createTextNode("null"));
                    } else {
                        sn.appendChild(dom.createTextNode(customerName));
                    }

                    // Storing the streetAddress
                    // Also replacing the "\n" in the data retrieved
                    sAddress = officeResultSet.getString("Address");
                    sAddress = sAddress.replace("\n", "");
                    Element sa = dom.createElement("street_address");
                    // Performing check on the data read
                    if (sAddress.isEmpty()) {
                        sa.appendChild(dom.createTextNode("null"));
                    } else {
                        sa.appendChild(dom.createTextNode(sAddress));
                    }

                    // Storing the city
                    sCity = officeResultSet.getString("City");
                    Element c = dom.createElement("city");
                    // Performing check on the data read
                    if (sCity == null || sCity.isEmpty()) {
                        c.appendChild(dom.createTextNode("null"));
                    } else {
                        c.appendChild(dom.createTextNode(sCity));
                    }

                    // Storing the region
                    sRegion = officeResultSet.getString("Region");
                    Element r = dom.createElement("region");
                    // Performing check on the data read
                    if (sRegion == null || sRegion.isEmpty()) {
                        r.appendChild(dom.createTextNode("null"));
                    } else {
                        r.appendChild(dom.createTextNode(sRegion));
                    }

                    // Storing the postalCode
                    sPostalCode = officeResultSet.getString("PostalCode");
                    Element pc = dom.createElement("postal_code");
                    // Performing check on the data read
                    if (sPostalCode == null || sPostalCode.isEmpty()) {
                        pc.appendChild(dom.createTextNode("null"));
                    } else {
                        pc.appendChild(dom.createTextNode(sPostalCode));
                    }

                    // Storing the country
                    sCountry = officeResultSet.getString("Country");
                    Element co = dom.createElement("country");
                    // Performing check on the data read
                    if (sCountry == null || sCountry.isEmpty()) {
                        co.appendChild(dom.createTextNode("null"));
                    } else {
                        co.appendChild(dom.createTextNode(sCountry));
                    }

                    // Storing the number of products supplied by the office in the given period
                    Element np = dom.createElement("num_products");
                    np.appendChild(dom.createTextNode(String.valueOf(officeResultSet.getInt("ProductsSold"))));

                    // Storing the total dollar value of the products supplied by the office in the given period
                    Element pv = dom.createElement("product_value");
                    pv.appendChild(dom.createTextNode(String.valueOf(officeResultSet.getDouble("TotalDollarValue"))));

                    // Appending the complete address in address element
                    Element address = dom.createElement("address");
                    address.appendChild(sa);
                    address.appendChild(c);
                    address.appendChild(r);
                    address.appendChild(pc);
                    address.appendChild(co);

                    // Appending the office details in office element
                    Element supplier = dom.createElement("office");
                    supplier.appendChild(sn);
                    supplier.appendChild(address);
                    supplier.appendChild(np);
                    supplier.appendChild(pv);

                    // Appending all the office details within officeList element
                    officeList.appendChild(supplier);
                }

                // Appending the officeList to DOM
                dom.appendChild(officeList);

            } catch (Exception e) {
                return null;
            }

            // Closing the result set
            officeResultSet.close();
        }
        // Catching SQLException
        catch (SQLException e) {
            return null;
        }
        // Running the finally block to close the result set & statement
        finally {
            if (officeResultSet != null) {
                try {
                    officeResultSet.close();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                }
            }

            if (statement != null) {
                try {
                    statement.close();
                } catch (SQLException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
        // Returning the officeList element
        return officeList;
    }
}
