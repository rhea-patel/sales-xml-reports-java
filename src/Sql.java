import java.io.*;
import java.sql.*;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

@SuppressWarnings("ALL")
public class Sql {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in); //creating scanner object
        LocalDate currentDate, endate; //creating Local Date instance to parse given String as Date
        //Try block for parsing Date and throwing a error if Incorrect Date is entered
        try {
            //Taking user Input
            System.out.println("Enter start date ");
            String strdate, enddate;
            strdate = sc.nextLine();
            //Input validation
            if(strdate == null || strdate.equals(" "))
            {
                System.out.println("Incorrect Date Input ");
                System.exit(0);
            }
            currentDate = LocalDate.parse(strdate);  //Automatically throws an error for incorrect date format
            System.out.println("Enter End date ");
            enddate = sc.nextLine();
            //Input validation
            if(enddate == null || enddate.equals(" "))
            {
                System.out.println("Incorrect Date Input ");
                System.exit(0);
            }
            endate = LocalDate.parse(enddate);
            //Input validation
            if (strdate.compareTo(enddate) > 0 )
            {
                System.out.println("Invalid Date Inputs start date greater than EndDate ");
                System.exit(0);
            }
            System.out.println("Enter the final file name with .xml in the end");
            String output = sc.nextLine();
            //Input Validation
            if (output == null || !output.endsWith(".xml"))
            {
                System.out.println("Wrong output file name see ya later ");
                System.exit(0);
            }
            //Getting the main Data from The sql queries function
            String h= sqlpart1(currentDate,endate);
            //checking if there was a connection established at all
            if (h == null)
            {
                System.out.println("Error connecting");
                System.exit(0);
            }
            //Adding the xml part through the prints tring function which adds the starting and end part to the string
            String temp = printString(h,currentDate,endate);
            //Validating if the write file function was able to successfully create a file
            boolean b = Writexml(temp,output);
            if (b)
            {
                System.out.println("Successfully Written");
            }
            else {
                System.out.println("Not  Written try again ");
                System.exit(0);
            }

        } catch (DateTimeException d) {  // Throwing an error if Date entered was incorrect
            System.out.println("Invalid Input date ");
        }


    }

    private static String sqlpart1(LocalDate str, LocalDate end)    {
        Statement statement;
        ResultSet outcome;
        Connection connection;

        //Trying to establish a connection to the database
        try {
            Class.forName("com.mysql.cj.jdbc.Driver").newInstance();
        } catch (Exception ex) {
            System.out.println("Error connecting to jdbc");
        }
        //Writing every query inside the try block so as to catch any Sql exemption or Connection error
        try {
            // Connect to the Dal database
            connection = DriverManager.getConnection("jdbc:mysql://db.cs.dal.ca:3306/csci3901",
                    "riyap", "B00930901");
            statement = connection.createStatement();
            //Question 1 query 1
            outcome = statement.executeQuery("SELECT c.CustomerName,c.Address,c.City,c.Region,c.PostalCode,c.Country,Sum(od.UnitPrice*od.Quantity) as TotalPrice, count(Distinct o.orderID) as D From" +
                    " customers as c join orders as o on (c.CustomerId = o.CustomerId) join orderdetails AS od ON (o.OrderId = od.OrderId) where" +
                    " o.OrderDate between" + "'" + str + "'" + "and " + "'" + end + "' group by c.CustomerID ;");
            //creating Dynamic Array lists to store the Data
            ArrayList<String> CustomerName = new ArrayList<>();
            ArrayList<String> Address = new ArrayList<>();
            ArrayList<String> City = new ArrayList<>();
            ArrayList<String> Region = new ArrayList<>();
            ArrayList<String> PostalCode = new ArrayList<>();
            ArrayList<String> Country = new ArrayList<>();
            ArrayList<Integer> count;
            count = new ArrayList<>();
            ArrayList<Double> TotalPrice = new ArrayList<>();
            //Going through the result set to store the data
            while (outcome.next()) {
                CustomerName.add(outcome.getString("CompanyName"));
                String h =  outcome.getString("Address").replace("\n"," ");
                Address.add(h);
                City.add(outcome.getString("City"));
                Region.add(outcome.getString("Region"));
                PostalCode.add(outcome.getString("PostalCode"));
                Country.add(outcome.getString("Country"));
                TotalPrice.add(outcome.getDouble("TotalPrice"));
                count.add(outcome.getInt("D"));
            }
            //Storing the result as a String in the form of xml
            String result1 = "";
            String q1 = "\t<customer_list>\n";
            StringBuilder q2 = new StringBuilder();
            for (int i = 0; i < CustomerName.size(); i++) {

                 q2.append("\t\t<customer>\n").append("\t\t\t<customer_name> ").append(CustomerName.get(i)).append("</customer_name>\n").append("\t\t\t<address>\n").append("\t\t\t\t<street_address>").append(Address.get(i)).append(" </street_address>\n").append("\t\t\t\t<city> ").append(City.get(i)).append(" </city>\n").append("\t\t\t\t<region> ").append(Region.get(i)).append("</region>\n").append("\t\t\t\t<postal_code>").append(PostalCode.get(i)).append(" </postal_code>\n").append("\t\t\t\t<country>").append(Country.get(i)).append(" </country>\n").append("\t\t\t</address>\n").append("\t\t\t<num_orders>").append(count.get(i)).append(" </num_orders>\n").append("\t\t\t<order_value>").append(TotalPrice.get(i)).append("</order_value>\n").append("\t\t</customer>\n");

            }
            q1 = q1 + q2 +"\t</customer_list>\n";
            result1 = result1 + q1;
            //Resetting temporary String
            q2 = new StringBuilder();
            //Question 2 Query 2
            outcome = statement.executeQuery("select p.ProductName,c.CategoryName,sum(od.Quantity) as q,s.CustomerName,sum(od.UnitPrice*od.Quantity) as total " +
                    " from products as p join categories as c on (p.CategoryID = c.CategoryID) join " +
                    " suppliers as s on (s.SupplierID = p.SupplierID) " +
                    " join orderdetails as od on (p.ProductID = od.ProductID) join orders as o on (o.OrderID = od.OrderID)" +
                    "where o.OrderDate between '"+ str+ "'" +"and" +"'" + end+"' group by od.ProductId;");
            //Creating hash map for each Category and arraylist for the rest of the data
            HashMap<String,ArrayList<Integer>> c = new HashMap<>();
            ArrayList<String> pname = new ArrayList<>();
            ArrayList<String> catname = new ArrayList<>();
            ArrayList<String> CustomerName2 = new ArrayList<>();
            ArrayList<Double> Total = new ArrayList<>();
            ArrayList<Integer> co = new ArrayList<>();
            //Looping through the whole Result set ot populate the data
            while (outcome.next()) {
                if (! catname.contains(outcome.getString("CategoryName"))) {
                    catname.add(outcome.getString("CategoryName"));
                    ArrayList<Integer> temp = new ArrayList<>();
                    temp.add(0,pname.size());
                    pname.add(outcome.getString("ProductName"));
                    CustomerName.add(outcome.getString("CustomerName"));
                    Total.add(outcome.getDouble("total"));
                    co.add(outcome.getInt("q"));
                    c.put(catname.get(catname.size() -1),temp);
                }
                else{
                    ArrayList<Integer> temp;
                    String key;
                    key = outcome.getString("CategoryName");
                    temp = c.get(key);
                    temp.add(pname.size());
                    pname.add(outcome.getString("ProductName"));
                    CustomerName.add(outcome.getString("CustomerName"));
                    Total.add(outcome.getDouble("total"));
                    co.add(outcome.getInt("q"));
                    c.put(key,temp);
                }
            }
            //Adding the data to Xml String format
            String result2 = "";
             q1 = "\t<product_list>\n";
            for (String key : c.keySet())
            {
                 q2.append("\t\t<category>\n").append("\t\t\t<category_name> ").append(key).append("</category_name>\n");
                 StringBuilder q3 = new StringBuilder();
                 for(int i : c.get(key)) {
                     q3.append("\t\t<product>\n").append("\t\t\t<product_name>").append(pname.get(i)).append(" </product_name>\n").append("\t\t\t<supplier_name> ").append(CustomerName2.get(i)).append(" </supplier_name>\n").append("\t\t\t<units_sold> ").append(co.get(i)).append("</units_sold>\n").append("\t\t\t<sale_value>").append(Total.get(i)).append(" </sale_value>\n").append("\t\t</product>\n");
                 }
                 q2.append(q3).append("\t\t</category>\n");
            }
            q1 = q1 + q2+ "\t</product_list>\n";
            result2 = result2 + q1;
            //Resetting temporary String
            new StringBuilder();
            // question 3 query 3
            outcome = statement.executeQuery("select s.CustomerName,sum(od.Quantity) as y,s.Address,s.City,s.Region,s.PostalCode,s.Country,Count(od.UnitPrice*od.Quantity) as TotalDollars" +
                    " FROM products AS p join categories as c on (p.CategoryID = c.CategoryID) join" +
                    " suppliers as s on (s.SupplierID = p.SupplierID)" +
                    "join orderdetails as od on (p.ProductID = od.ProductID) join orders as o on (o.OrderID = od.OrderID) where" +
                    " o.OrderDate between '" + str + "'" +  " and " +"'"+ end + "' group by s.SupplierID;");
            //creating Dynamic Array lists to store the Data
            ArrayList<String> Cn = new ArrayList<>();
            ArrayList<String> sAD = new ArrayList<>();
            ArrayList<String> SCITY = new ArrayList<>();
            ArrayList<String> sregion = new ArrayList<>();
            ArrayList<String> spincode = new ArrayList<>();
            ArrayList<String> scountry = new ArrayList<>();
            ArrayList<Double> TotalDollars = new ArrayList<>();
            ArrayList<Integer> count2 = new ArrayList<>();
            //Looping through th data set to populate the Data
            while (outcome.next()) {
                    Cn.add(outcome.getString("CompanyName"));
                    String h =  outcome.getString("Address").replace("\n"," ");
                    sAD.add(h);
                    SCITY.add(outcome.getString("City"));
                    sregion.add(outcome.getString("Region"));
                    spincode.add(outcome.getString("PostalCode"));
                    scountry.add(outcome.getString("Country"));
                    TotalDollars.add(outcome.getDouble("TotalDollars"));
                    count2.add(outcome.getInt("y"));
            }
            //Closing the result set
            outcome.close();
            //Concvertign teh data to xml string format
            String result3 = "";
            q1 = "\t<supplier_list>\n";
            q2 = new StringBuilder();
            for (int i = 0; i < Cn.size(); i++) {

                q2.append("\t\t<supplier>\n").append("\t\t\t<supplier_name> ").append(Cn.get(i)).append("</supplier_name>\n").append("\t\t\t<address>\n").append("\t\t\t\t<street_address> ").append(sAD.get(i)).append(" </street_address>\n").append("\t\t\t\t<city> ").append(SCITY.get(i)).append(" </city>\n").append("\t\t\t\t<region> ").append(sregion.get(i)).append(" </region>\n").append("\t\t\t\t<postal_code> ").append(spincode.get(i)).append(" </postal_code>\n").append("\t\t\t\t<country> ").append(scountry.get(i)).append(" </country>\n").append("\t\t\t</address>\n").append("\t\t\t<num_products> ").append(count2.get(i)).append(" </num_products>\n").append("\t\t\t<product_value> ").append(TotalDollars.get(i)).append(" </product_value>\n").append("\t\t</supplier>\n");

            }
            q1 = q1 + q2 +"\t</supplier_list>\n";
            result3 = result3 + q1;
            return  result1 + result2 + result3;  //Adding the result sets and returning the Data part in XmlString format


        } catch (SQLException throwables) { //Catching any sql exceptions and returning null if so
            throwables.printStackTrace();
            System.out.println("Unxpected Sql exception occured I guess I lose Marks");
            return null;
        }
    }

        private static String printString(String fin,LocalDate str,LocalDate enddate)
        {
            //The starting part of the xml String format
            String fin1 = "<?xml version=\"1.0\" encoding=\"UTF-8\" ?> \n" ;
            //The period part of the xml String
             String fin2= "<period_summary> \n" +
	                           "\t<period> \n" +
		                       "\t\t<start_date>" + str + " </start_date> \n"+
		                       "\t\t<end_date>" + enddate + "</end_date> \n"+
                           "\t</period> \n";
             //Adding all the strings needed to create an end result
            return fin1+ fin2 +fin + "</period_summary> \n";
        }
        private static boolean Writexml(String w,String file)
        {
            //Creating a new File
            File newf = new File(file);
            try { //Writing a try block to catch if file already present
                //Writing the Given String into the File named by the given name
                newf.createNewFile();
                FileWriter fw= new FileWriter(newf);
                BufferedWriter bw = new BufferedWriter(fw);
                bw.write(w);
                bw.close();
                return true ;

            } catch (IOException e) {  //Throwing error if Write was unsuccessfully
                System.out.println("Unable to write to file Maybe there is already one ");
                e.printStackTrace();
                return false;
            }

        }

    }

