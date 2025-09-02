import java.util.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

class HotelManagementSystem {

	public static void main(String[] args) throws Exception {
		try {
			Scanner sc = new Scanner(System.in);
			Class.forName("com.mysql.cj.jdbc.Driver");
			String dbUrl = "jdbc:mysql://localhost:3306/HotelManagement";
			String dbUser = "root";
			String dbPass = "";
			Connection con = DriverManager.getConnection(dbUrl, dbUser, dbPass);
			if (con != null) {
				System.out.println("Conncection Success");
				Statement st = con.createStatement();
				System.out.println("----------------------------------------------");
				System.out.println("|     WELCOME TO HOTEL MANAGEMENT SYSTEM     |");
				System.out.println("----------------------------------------------");
				boolean b1 = true;
				Owner ow = new Owner(con, st);
				Customer oc = new Customer(con, st);
				while (b1) {
					System.out.println();
					System.out.println("---------------------------------------");
					System.out.println("|Press 1 to Access Owner Portal       | ");
					System.out.println("|Press 2 to Access Customer Portal    |");
					System.out.println("|Press 3 to Exit from System          |");
					System.out.println("---------------------------------------");
					System.out.print("Enter your choice : ");
					int n = sc.nextInt();
					switch (n) {
					case 1:
						System.out.println();
						System.out.println("------------------------");
						System.out.println("|     OWNER PORTAL     |");
						System.out.println("------------------------");
						boolean b = true;
						while (b) {
							System.out.println();
							System.out.println("--------------------------------------");
							System.out.println("|Press 1 to Insert Room Details      |");
							System.out.println("|Press 2 to Update Room Details      |");
							System.out.println("|Press 3 to Delete Room Details      |");
							System.out.println("|Press 4 to Display Room Details     |");
							System.out.println("|Press 5 to Display Customer Details |");
							System.out.println("|Press 6 to Update Customer Details  |");
							System.out.println("|Press 7 to Exit from Owner Portal   |");
							System.out.println("--------------------------------------");
							System.out.print("Enter your choice : ");
							int n1 = sc.nextInt();
							System.out.println();
							switch (n1) {
							case 1:
								ow.insertDetails();
								break;
							case 2:
								ow.updateRoomDetails();
								break;
							case 3:
								ow.deleteRoomDetails();
								break;
							case 4:
								ow.displayRoomDetails();
								break;
							case 5:
								ow.displayCustomerDetails();
								break;
							case 6:
								ow.updateCustomerDetails();
								break;
							case 7:
								System.out.println();
								System.out.println("THANK YOU FOR USING OWNER PORTAL");
								b = false;
								break;
							default:
								System.out.println();
								System.out.println("Enter choice between 1 to 7 only");
								break;
							}
						}
						break;
					case 2:
						System.out.println();
						System.out.println("---------------------------");
						System.out.println("|     CUSTOMER PORTAL     |");
						System.out.println("---------------------------");
						boolean b2 = true;
						while (b2) {
							System.out.println();
							System.out.println("-----------------------------------------------------------");
							System.out.println("|Press 1 to View Available Room List                      |");
							System.out.println("|Press 2 to See Facilties We Provide In Each Type Of Room |");
							System.out.println("|Press 3 for Booking As Per Your Room Selection           |");
							System.out.println("|Press 4 to Exit from Customer Portal                     |");
							System.out.println("-----------------------------------------------------------");
							System.out.print("Enter your choice : ");
							int n2 = sc.nextInt();
							switch (n2) {
							case 1:
								oc.displayAvailableRooms();
								break;
							case 2:
								oc.displayFacilities();
								break;
							case 3:
								oc.bookingRooms();
								break;
							case 4:
								System.out.println();
								System.out.println("THANK YOU FOR USING CUSTOMER PORTAL");
								b2 = false;
								break;
							default:
								System.out.println();
								System.out.println("Enter choice between 1 to 4 only");
								break;
							}
						}
						break;
					case 3:
						System.out.println();
						System.out.println("THANK YOU FOR USING OUR SYSTEM");
						b1 = false;
						con.close();
						System.exit(0);
						break;
					default:
						System.out.println();
						System.out.println("Enter choice between 1 to 3 only");
						break;
					}
				}
			} else {
				System.out.println("Connection Fail");
			}
		} catch (Exception e) {
			System.out.println();
			System.out.println(e);
		} finally {
			System.out.println();
			System.out.println("EXCEPTION OCCURED GIVE INPUT PROPERLY");
		}
	}

	public boolean validateRoom(Connection con, int roomNo, String roomType) throws Exception {
		String validationQuery = "select count(*) from room where room_no = ? and room_type = ? and room_available = 1";
		PreparedStatement pst = con.prepareStatement(validationQuery);
		pst.setInt(1, roomNo);
		pst.setString(2, roomType);
		ResultSet rs10 = pst.executeQuery();
		if (rs10.next() && rs10.getInt(1) > 0) {
			return true;
		}
		return false;
	}

	public boolean validateNumberOfRoom(Connection con) throws Exception {
		String fetchQuery = "select count(*) from room where room_available = 1";
		PreparedStatement pst = con.prepareStatement(fetchQuery);
		ResultSet rs11 = pst.executeQuery();
		if (rs11.next() && rs11.getInt(1) > 0) {
			return true;
		}
		return false;
	}

	public boolean validateUpdateCustomer(Connection con) throws Exception {
		String checkQuery = "select count(*) from customer where customer_name != null";
		PreparedStatement pst = con.prepareStatement(checkQuery);
		ResultSet rs11 = pst.executeQuery();
		if (rs11.next() && rs11.getInt(1) > 0) {
			return true;
		}
		return false;
	}

	public boolean validateUpdateRoom(Connection con) throws Exception {
		String checkQuery = "select count(*) from room where room_type != null";
		PreparedStatement pst = con.prepareStatement(checkQuery);
		ResultSet rs12 = pst.executeQuery();
		if (rs12.next() && rs12.getInt(1) > 0) {
			return true;
		}
		return false;
	}
}
class Owner {
	Scanner sc = new Scanner(System.in);
	Connection con;
	Statement st;
	PreparedStatement pst;
	HotelManagementSystem obj1 = new HotelManagementSystem();
	Room ob;
	double newTotalBill;
	Owner(Connection con, Statement st) {
		this.con = con;
		this.st = st;
	}

	Owner() {

	}

	void insertDetails() throws Exception {
		boolean rType = true;
		boolean r = true;
		System.out.println();
		System.out.println("-------------------------------");
		System.out.println("|     INSERT ROOM DETAILS     |");
		System.out.println("-------------------------------");
		System.out.print("Enter room number : ");
		int room_number = sc.nextInt();
		System.out.print("Enter room type as normal , medium or executive : ");
		String room_type = sc.next().toLowerCase();
		if (room_type.equals("normal") || room_type.equals("medium") || room_type.equals("executive")) {

		} else {
			while (r) {
				System.out.print("Invalid Room Type Input , Enter Room Type As Normal Or Medium Or Executive : ");
				room_type = sc.next().toLowerCase();
				if (room_type.equals("normal") || room_type.equals("medium") || room_type.equals("executive")) {
					r = false;
					break;
				}
			}
		}
		System.out.print("Enter availability of room (1[available] or 0[not available]) : ");
		int room_available = sc.nextInt();
		if (room_available == 0 || room_available == 1) {

		} else {
			while (rType) {
				System.out.print("Invalid Room Available Input , Enter 1 If Available And 0 If Not Available : ");
				room_available = sc.nextInt();
				if (room_available == 0 || room_available == 1) {
					rType = false;
					break;
				}
			}
		}
		System.out.print("Enter room price as per room type : ");
		double room_price = sc.nextDouble();
		ob = new Room(room_number, room_type, room_available, room_price);
		Hotel1 o = new Hotel1();
		o.insertLast(ob);
		o.display();
		String insertQuery = "insert into room(room_no , room_type , room_available , room_price) values(? , ? , ? , ?)";
		pst = con.prepareStatement(insertQuery);
		pst.setInt(1, room_number);
		pst.setString(2, room_type);
		pst.setInt(3, room_available);
		pst.setDouble(4, room_price);
		int rs1 = pst.executeUpdate();
		if (rs1 > 0) {
			System.out.println("Inserted successfully");
		} else {
			System.out.println("Insertion fail");
		}
	}

	void updateRoomDetails() throws Exception {
		boolean r1 = true;
		boolean r2 = true;
		System.out.println();
		System.out.println("----------------------------------------------");
		System.out.println("|     UPDATE ROOM DETAILS BY ROOM NUMBER     |");
		System.out.println("----------------------------------------------");
		if (obj1.validateNumberOfRoom(con)) {
			System.out.print("Enter room number : ");
			int roomNumber = sc.nextInt();
			System.out.print("Enter new room type as normal , medium or executive : ");
			String newRoomType = sc.next();
			if (newRoomType.equals("normal") || newRoomType.equals("medium") || newRoomType.equals("executive")) {

			} else {
				while (r1) {
					System.out.print("Invalid Room Type Input , Enter Room Type As Normal Or Medium Or Executive : ");
					newRoomType = sc.next().toLowerCase();
					if (newRoomType.equals("normal") || newRoomType.equals("medium")
							|| newRoomType.equals("executive")) {
						r1 = false;
						break;
					}
				}
			}
			System.out.print("Enter new room availability : ");
			int newAvailability = sc.nextInt();
			if (newAvailability == 0 || newAvailability == 1) {

			} else {
				while (r2) {
					System.out.print("Invalid Room Available Input , Enter 1 If Available And 0 If Not Available : ");
					newAvailability = sc.nextInt();
					if (newAvailability == 0 || newAvailability == 1) {
						r2 = false;
						break;
					}
				}
			}
			System.out.print("Enter new room price : ");
			double newPrice = sc.nextDouble();
			String upDateQuery = "update room set room_type = ? , room_available = ? , room_price = ? where room_no = ? ";
			pst = con.prepareStatement(upDateQuery);
			pst.setString(1, newRoomType);
			pst.setInt(2, newAvailability);
			pst.setDouble(3, newPrice);
			pst.setInt(4, roomNumber);
			int rs2 = pst.executeUpdate();
			if (rs2 > 0) {
				System.out.println("Update success");
			} else {
				System.out.println("Update fail or room number not found or no data in column");
			}
		} else {
			System.out.println("No Rooms In DataBase To Be Updated");
		}
	}

	void deleteRoomDetails() throws Exception {
		System.out.println();
		System.out.println("-----------------------------------------");
		System.out.println("|     DELETE RECORDS BY ROOM NUMBER     |");
		System.out.println("-----------------------------------------");
		System.out.print("Enter room number : ");
		int number = sc.nextInt();
		String deleteQuery = "delete from room where room_no = '" + number + "' ";
		int rs3 = st.executeUpdate(deleteQuery);
		if (rs3 > 0) {
			System.out.println("Deleted successfully");
		} else {
			System.out.println("Delete fail or no data in column");
		}
	}

	void displayRoomDetails() throws Exception {
		System.out.println();
		System.out.println("-----------------------------");
		System.out.println("|     VIEW ROOM DETAILS     |");
		System.out.println("-----------------------------");
		String viewQuery = "select * from room";
		ResultSet rs4 = st.executeQuery(viewQuery);
		
			while (rs4.next()) {
				System.out.println("Room number = " + rs4.getInt(1) + "\t" + " Room type = " + rs4.getString(2) + "\t"
						+ " Room Availability = " + rs4.getInt(3) + "\t" + " Room price = " + rs4.getDouble(4));
			}
		
	}

	void displayCustomerDetails() throws Exception {
		System.out.println();
		System.out.println("---------------------------------");
		System.out.println("|     VIEW CUSTOMER DETAILS     |");
		System.out.println("---------------------------------");
		String cViewQuery = "select * from customer";
		ResultSet rs5 = st.executeQuery(cViewQuery);
					while (rs5.next()) {
				System.out.println("Customer Name = " + rs5.getString(1) + "\t" + "Customer Room Number = "
						+ rs5.getInt(2) + "\t" + "Customer Room Type = " + rs5.getString(3) + "\t"
						+ "Customer Check In Date = " + rs5.getString(4) + "  \t" + "Customer Check Out Date = "
						+ rs5.getString(5) + "\t" + "Customer Total Payment = " + rs5.getDouble(6));
				System.out.println();
			}
		
	}

	void updateCustomerDetails() throws Exception {
		boolean b5 = true;
		boolean b6 = true;
		System.out.println();
		System.out.println("----------------------------------------------------");
		System.out.println("|     UPDATE CUSTOMER DETAILS BY CUSTOMER NAME     |");
		System.out.println("----------------------------------------------------");
		while (b5) {
			if (obj1.validateUpdateCustomer(con)) {
				System.out.print("Enter customer name : ");
				String cName = sc.nextLine().toLowerCase();
				if (cName.length() >= 2) {
					for (int i = 0; i < cName.length(); i++) {
						if ((cName.charAt(i) >= 'a' && cName.charAt(i) <= 'z') || cName.charAt(i) == ' ') {
							b5 = false;
						} else {
							b5 = true;
						}
					}
				} else {
					System.out.println("Customer name must be greater than 1 character");
					b5 = true;
				}
				if (b5 == true) {
					System.out.println("Invalid Customer Name");
				} else {
					System.out.print("Enter new customer room number : ");
					int newCroomNo = sc.nextInt();
					System.out.print("Enter new customer room type : ");
					String newCroomType = sc.next();
					if (newCroomType.equals("normal") || newCroomType.equals("medium")
							|| newCroomType.equals("executive")) {

					} else {
						while (b6) {
							System.out.print(
									"Invalid Room Type Input , Enter Room Type As Normal Or Medium Or Executive : ");
							newCroomType = sc.next().toLowerCase();
							if (newCroomType.equals("normal") || newCroomType.equals("medium")
									|| newCroomType.equals("executive")) {
								b6 = false;
								break;
							}
						}
					}
					System.out.print("Enter new check in date in (DD-MM-YY) : ");
					String newCheckInDate = sc.next();
					System.out.print("Enter new check out date in (DD-MM-YY) : ");
					String newCheckOutDate = sc.next();
					long newtotalDays = 0;
					double newcustomer_totalPayment = 0;
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
					LocalDate date1 = LocalDate.parse(newCheckInDate, formatter);
					LocalDate date2 = LocalDate.parse(newCheckOutDate, formatter);
					newtotalDays = ChronoUnit.DAYS.between(date1, date2);
					String fetchQuery = "select * from room where room_no = ?";
					pst = con.prepareStatement(fetchQuery);
					pst.setInt(1,newCroomNo);
					ResultSet rs = pst.executeQuery();
					while(rs.next())
					{
						newTotalBill = rs.getDouble("room_price");
					}
					newcustomer_totalPayment = newtotalDays * newTotalBill;
					System.out.println("Total payment = " + newcustomer_totalPayment);
					String upQuery = "update customer set room_no = ? , customer_roomType = ? , customer_checkInDate = ? , customer_checkOutDate = ? , customer_totalPayment = ?  where customer_name = ? ";
					pst = con.prepareStatement(upQuery);
					pst.setInt(1, newCroomNo);
					pst.setString(2, newCroomType);
					pst.setString(3, newCheckInDate);
					pst.setString(4, newCheckOutDate);
					pst.setDouble(5, newcustomer_totalPayment);
					pst.setString(6, cName);
					int rs6 = pst.executeUpdate();
					if (rs6 > 0) {
						System.out.println("Update success");
					} else {
						System.out.println("Update fail or user name not found or no data in column");
					}
				}
			} else {
				System.out.println("No Customer In DataBase To Be Updated");
				break;
			}
			sc.nextLine();
		}
	}
}

class Customer{
	Scanner sc = new Scanner(System.in);
	Connection con;
	Statement st;
	HotelManagementSystem ob = new HotelManagementSystem();
	double totalBill;
	PreparedStatement pst;
	Customer(Connection con, Statement st) {
		this.con = con;
		this.st = st;
	}

	void displayAvailableRooms() throws Exception {
		System.out.println();
		System.out.println("-------------------------------");
		System.out.println("|     AVAILABLE ROOM LIST     |");
		System.out.println("-------------------------------");
		String viewQuery = "select * from room where room_available = 1";
		ResultSet rs7 = st.executeQuery(viewQuery);
		
			while (rs7.next()) {
				System.out.println("Room number = " + rs7.getInt(1) + "\t" + " Room type = " + rs7.getString(2) + "\t"
						+ " Room Availability = " + rs7.getInt(3) + "\t" + " Room price = " + rs7.getDouble(4));
			}
		
	}

	void displayFacilities() {
		System.out.println();
		System.out.println("FACILITIES IN NORMAL TYPE ROOM");
		System.out.println("---------------------------------------------------------------------");
		System.out.println("1.Basic Furniture: Bed(s), desk, chair, and a small table.");
		System.out.println("2.Private Bathroom: Ensuite bathroom with a shower or bathtub.");
		System.out.println("3.Television: Usually a standard TV with cable or satellite channels.");
		System.out.println("4.Air Conditioning/Heating: Climate control for comfort.");
		System.out.println("5.Wi-Fi Access: Basic internet connectivity for guests.");
		System.out.println("---------------------------------------------------------------------");
		System.out.println();
		System.out.println("FACILITIES IN MEDIUM ROOM");
		System.out.println("----------------------------------------------------------------------------------");
		System.out.println("1.Enhanced Amenities: Larger than a normal room with more space.");
		System.out.println("2.Mini Refrigerator: Small fridge for keeping drinks and snacks cool.");
		System.out.println("3.Work Area: Desk space with additional amenities like a lamp and office supplies.");
		System.out.println("4.Upgraded Toiletries: Better quality toiletries and more variety.");
		System.out.println("5.Room Service: Option for guests to order food and beverages to their room.");
		System.out.println("----------------------------------------------------------------------------------");
		System.out.println();
		System.out.println("FACILITES IN EXECUTIVE ROOM");
		System.out.println(
				"---------------------------------------------------------------------------------------------------");
		System.out.println("1.Luxury Bedding: Higher quality mattress and linens for enhanced comfort.");
		System.out.println("2.Executive Lounge Access: Access to a private lounge with complimentary refreshments.");
		System.out.println(
				"3.Advanced Entertainment: High-definition TV with premium channels or in-room entertainment system.");
		System.out.println(
				"4.Coffee Maker/Tea Service: In-room coffee machine or kettle with a selection of teas and coffees.");
		System.out.println("5.Robes and Slippers: Complimentary bathrobes and slippers for use during the stay.");
		System.out.println(
				"---------------------------------------------------------------------------------------------------");
	}

	void bookingRooms() throws Exception {
		boolean bookingSuccessful = false;
		boolean b = true;
		while (!bookingSuccessful) {
			System.out.println();
			System.out.println("----------------------------");
			System.out.println("|     CUSTOMER DETAILS     |");
			System.out.println("----------------------------");
			if (!(ob.validateNumberOfRoom(con))) {
				System.out.println("No Rooms Available For Booking");
				break;
			}
			System.out.print("Enter customer name : ");
			String customer_name = sc.nextLine().toLowerCase();
			if (customer_name.length() > 1) {
				for (int i = 0; i < customer_name.length(); i++) {
					if (!(customer_name.charAt(i) >= 'a' && customer_name.charAt(i) <= 'z')) {
						continue;
					}
				}
				System.out.print("Enter customer room number from the available room list : ");
				int customer_roomNo = sc.nextInt();
				System.out.print("Enter customer room type from the available room list (normal/medium/executive) : ");
				String customer_roomType = sc.next().toLowerCase();
				if (!(customer_roomType.equals("normal") || customer_roomType.equals("medium")
						|| customer_roomType.equals("executive"))) {
					System.out.println("Invalid Room Type Input, Enter Room Type As Normal Or Medium Or Executive");
					continue;
				}
				if (ob.validateRoom(con, customer_roomNo, customer_roomType)) {
					System.out.print("Enter customer check in date in (DD-MM-YY) : ");
					String customer_checkInDate = sc.next();
					System.out.print("Enter customer check out date in (DD-MM-YY) : ");
					String customer_checkOutDate = sc.next();
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
					LocalDate date1 = LocalDate.parse(customer_checkInDate, formatter);
					LocalDate date2 = LocalDate.parse(customer_checkOutDate, formatter);
					long totalDays = ChronoUnit.DAYS.between(date1, date2);
					double customer_totalPayment = 0;
					String fetchQuery = "select * from room where room_no = ?";
					pst = con.prepareStatement(fetchQuery);
					pst.setInt(1,customer_roomNo);
					ResultSet rs = pst.executeQuery();
					while(rs.next())
					{
						totalBill = rs.getDouble("room_price");
					}
					customer_totalPayment = totalDays * totalBill;
					System.out.println("Total payment = " + customer_totalPayment);
					String inquery = "insert into customer(customer_name , room_no , customer_roomType , customer_checkInDate , customer_checkOutDate , customer_totalPayment) values (? , ? , ? , ? , ? , ?)";
					PreparedStatement pst1 = con.prepareStatement(inquery);
					pst1.setString(1, customer_name);
					pst1.setInt(2, customer_roomNo);
					pst1.setString(3, customer_roomType);
					pst1.setString(4, customer_checkInDate);
					pst1.setString(5, customer_checkOutDate);
					pst1.setDouble(6, customer_totalPayment);
					int rs8 = pst1.executeUpdate();
					System.out.println("Room Booked successfully");
					String roomUpdateQuery = "update room set room_available = 0 where room_no = ?";
					PreparedStatement pst2 = con.prepareStatement(roomUpdateQuery);
					pst2.setInt(1, customer_roomNo);
					int rs9 = pst2.executeUpdate();
					bookingSuccessful = true;
					sc.nextLine();
				} else {
					System.out.println("Invalid Room Number or Room Type. Please try again.");
					sc.nextLine();
					continue;
				}
				b = false;
			} if(b==true){
				System.out.println("Name must be greater than one character");
				continue;
			}
		}
	}
}

class Hotel1 {
	class Node {
		Room obj;
		Node next;

		Node(Room obj) {
			this.obj = obj;
			this.next = null;
		}
	}

	Node first = null;

	void insertLast(Room obj) {
		Node n = new Node(obj);
		if (first == null) {
			first = n;
		} else {
			Node temp = first;
			while (temp.next != null) {
				temp = temp.next;
			}
			temp.next = n;
		}
	}

	void display() {
		Node temp = first;
		while (temp != null) {
			System.out.println(temp.obj + "->");
			temp = temp.next;
		}
	}
}

class Room {
	public static Room obj;
	int roomNumber;
	String roomType;
	int roomAvailable;
	double roomPrice;

	public Room() {
	}

	public Room(int roomNumber, String roomType, int roomAvailable, double roomPrice) {
		this.roomNumber = roomNumber;
		this.roomType = roomType;
		this.roomAvailable = roomAvailable;
		this.roomPrice = roomPrice;
	}

	public int getRoomNumber() {
		return roomNumber;
	}

	public void setRoomNumber(int roomNumber) {
		this.roomNumber = roomNumber;
	}

	public String getRoomType() {
		return roomType;
	}

	public void setRoomType(String roomType) {
		this.roomType = roomType;
	}

	public int getRoomAvailable() {
		return roomAvailable;
	}

	public void setRoomAvailable(int roomAvailable) {
		this.roomAvailable = roomAvailable;
	}

	public double getRoomPrice() {
		return roomPrice;
	}

	public void setRoomPrice(double roomPrice) {
		this.roomPrice = roomPrice;
	}

	@Override
	public String toString() {
		return "Room [roomNumber=" + roomNumber + ", roomType=" + roomType + ", roomAvailable=" + roomAvailable
				+ ", roomPrice=" + roomPrice + "]";
	}
}