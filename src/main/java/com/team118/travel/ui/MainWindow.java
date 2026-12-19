package com.team118.travel.ui;

import com.team118.travel.model.Entities.*;
import com.team118.travel.service.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

/** NOMAD desktop client. Java Swing only. All mutations use the team's service layer. */
public class MainWindow extends JFrame {
    private static final Color INK = new Color(17,29,51), MID = new Color(80,96,118);
    private static final Color SKY = new Color(236,244,251), WHITE = Color.WHITE;
    private static final Color LINE = new Color(225,232,241), NAV = new Color(15,31,54);
    private static final Color TEAL = new Color(0,156,147), BLUE = new Color(39,101,208);
    private static final Color LIGHT_TEAL = new Color(229,248,245), RED = new Color(199,65,75);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font TITLE = new Font("Segoe UI", Font.BOLD, 30);
    private static final String ADMIN_EMAIL = "admin@nomad.app";
    private static final String ADMIN_PASS = "Admin123!"; // Local coursework demo only; never use in production.

    private final DataStore data;
    private final AccountService accounts;
    private final DestinationService destinations;
    private final HotelService hotels;
    private final BookingService bookings;
    private final TripService trips;
    private final CardLayout rootCards = new CardLayout();
    private final JPanel root = new JPanel(rootCards);
    private final CardLayout contentCards = new CardLayout();
    private final JPanel content = new JPanel(contentCards);
    private final Map<String, JButton> nav = new LinkedHashMap<>();
    private final JLabel userLabel = label("", 13, true, INK);
    private final JLabel sideUser = label("", 13, true, WHITE);
    private final JLabel sideRole = label("", 11, false, new Color(164,188,211));
    private Traveler user;
    private boolean admin;
    private String active = "Overview";
    private JTextField loginEmail;
    private JPasswordField loginPassword;
    private JLabel loginError;
    private JPanel destinationResults;
    private String searchValue = "";

    public MainWindow(DataStore data) {
        super("NOMAD | Travel planning & booking | Team 118");
        this.data = data; accounts = new AccountService(data);
        destinations = new DestinationService(data); hotels = new HotelService(data);
        bookings = new BookingService(data, hotels); trips = new TripService(data);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060,700)); setSize(1380,860);
        setLocationRelativeTo(null);
        setContentPane(root);
        root.add(buildAuthScreen(), "auth");
        root.add(buildAppShell(), "app");
        rootCards.show(root, "auth"); // Login required before entering the application.
    }

    // ------ Design system ---------------------------------------------------
    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size)); l.setForeground(color);
        return l;
    }
    private static JPanel transparent() { JPanel p = new JPanel(); p.setOpaque(false); return p; }
    private static void gap(JPanel p, int px) { p.add(Box.createVerticalStrut(px)); }
    private static void left(JPanel p, JComponent c) { c.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(c); }
    private static JPanel vbox() { JPanel p = transparent(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); return p; }
    private static JPanel row(int gap) { JPanel p = transparent(); p.setLayout(new FlowLayout(FlowLayout.LEFT,gap,0)); return p; }
    private static JButton button(String text, boolean primary) { return button(text, primary ? TEAL : WHITE, primary ? WHITE : INK); }
    private static JButton button(String text, Color bg, Color fg) {
        return new JButton(text) {
            {setFont(BOLD); setForeground(fg); setFocusPainted(false); setContentAreaFilled(false);setBorder(new EmptyBorder(13,20,13,20)); setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D gg=(Graphics2D)g.create(); gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill=getModel().isPressed()?bg.darker():(getModel().isRollover()?new Color(Math.max(0,bg.getRed()-8),Math.max(0,bg.getGreen()-8),Math.max(0,bg.getBlue()-8)):bg);
                gg.setColor(fill);gg.fillRoundRect(0,0,getWidth(),getHeight(),13,13);
                if(bg.equals(WHITE)){gg.setColor(LINE); gg.drawRoundRect(0,0,getWidth()-1,getHeight()-1,13,13);}gg.dispose();super.paintComponent(g);
            }
        };
    }
    private static class Surface extends JPanel {
        private final Color bg; private final int radius;
        Surface(Color c,int r){bg=c;radius=r;setOpaque(false);}
        @Override protected void paintComponent(Graphics g){Graphics2D gg=(Graphics2D)g.create();gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);gg.setColor(bg);gg.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);gg.dispose();super.paintComponent(g);}
    }
    private static JComponent card(Component child) {
        Surface shell = new Surface(WHITE,20); shell.setLayout(new BorderLayout());shell.setBorder(new EmptyBorder(22,24,22,24));shell.add(child,BorderLayout.CENTER);return shell;
    }
    private static JTextField input(String value) {
        JTextField f=new JTextField(value); f.setFont(BODY);f.setForeground(INK);f.setBackground(WHITE);
        f.setCaretColor(TEAL);f.setPreferredSize(new Dimension(270,44));f.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE,1,true),new EmptyBorder(9,13,9,13)));return f;
    }
    private static JPasswordField password() {
        JPasswordField f=new JPasswordField();f.setFont(BODY);f.setPreferredSize(new Dimension(270,44));f.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE,1,true),new EmptyBorder(9,13,9,13)));return f;
    }
    private static JPanel field(String title, JComponent input) {
        JPanel p=vbox();left(p,label(title,12,true,INK));gap(p,7);input.setMaximumSize(new Dimension(Integer.MAX_VALUE,46));left(p,input);return p;
    }
    private static Color destinationColor(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "alexandria" -> new Color(57,130,169);
            case "cairo" -> new Color(177,123,81);
            case "luxor" -> new Color(170,119,87);
            case "aswan" -> new Color(97,151,137);
            case "dahab" -> new Color(58,149,174);
            case "siwa oasis" -> new Color(134,145,102);
            default -> new Color(78,111,154);
        };
    }
    /** Photos are local files downloaded once by scripts/download-photos.ps1.
     *  The original gradient remains available if photos are not installed. */
    private static final class TravelPhotos {
        private static final Map<String, BufferedImage> loaded = new HashMap<>();
        private static final Set<String> checked = new HashSet<>();
        static String photoName(String name) {
            String key = name.toLowerCase(Locale.ROOT).trim();
            if (key.contains("alexandria")) return "alexandria";
            if (key.contains("luxor")) return "luxor";
            if (key.contains("aswan")) return "aswan";
            if (key.contains("dahab")) return "dahab";
            if (key.contains("siwa")) return "siwa";
            if (key.contains("cairo") || key.contains("egypt")) return "cairo";
            return null;
        }
        static synchronized BufferedImage get(String name) {
            String key=photoName(name);
            if(key==null) return null;
            if(!checked.contains(key)) {
                checked.add(key);
                try { File file=new File("assets/photos/"+key+".jpg");
                    if(file.isFile())loaded.put(key,ImageIO.read(file));
                } catch(Exception ignored) { /* use the painted fallback */ }
            }
            return loaded.get(key);
        }
        static void drawCover(Graphics2D g,BufferedImage image,int x,int y,int width,int height) {
            if(image==null || width<=0 || height<=0) return;
            double scale=Math.max((double)width/image.getWidth(),(double)height/image.getHeight());
            int w=(int)Math.ceil(image.getWidth()*scale),h=(int)Math.ceil(image.getHeight()*scale);
            g.drawImage(image,x+(width-w)/2,y+(height-h)/2,w,h,null);
        }
    }
    private static class Scenic extends JPanel {
        private final Color base; private final String name;
        Scenic(String name){this.name=name;this.base=destinationColor(name);setOpaque(false);}
        @Override protected void paintComponent(Graphics g) {
            Graphics2D gg=(Graphics2D)g.create();gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            gg.setClip(new RoundRectangle2D.Double(0,0,w,h,18,18));
            BufferedImage photo=TravelPhotos.get(name);
            if(photo!=null) {
                TravelPhotos.drawCover(gg,photo,0,0,w,h);
                gg.setPaint(new GradientPaint(0,h*0.30f,new Color(12,23,37,0),0,h,new Color(9,20,35,205)));
                gg.fillRect(0,0,w,h);
            } else {
                gg.setPaint(new GradientPaint(0,0,base.brighter(),w,h,base.darker()));gg.fillRect(0,0,w,h);
                gg.setColor(new Color(255,255,255,36));gg.fillOval(w-150,-90,230,230);gg.fillOval(-70,h-40,270,130);
                gg.setColor(new Color(255,255,255,48));int[] xs={0,w/3,w/2,w};int[] ys={h,h/2+30,h/2+75,h};gg.fillPolygon(xs,ys,4);
            }
            gg.setColor(WHITE);gg.setFont(new Font("Segoe UI",Font.BOLD,26));gg.drawString(name,22,h-27);gg.dispose();
        }
    }

    /** Small photo preview for trip and hotel rows; represents the destination, not the hotel. */
    private static final class PhotoThumb extends JPanel {
        private final String destination;
        PhotoThumb(String destination) { this.destination=destination;setOpaque(false);setPreferredSize(new Dimension(104,76)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D gg=(Graphics2D)g.create();gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            gg.setClip(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),12,12));
            BufferedImage image=TravelPhotos.get(destination);
            if(image!=null) TravelPhotos.drawCover(gg,image,0,0,getWidth(),getHeight());
            else {gg.setPaint(new GradientPaint(0,0,destinationColor(destination).brighter(),getWidth(),getHeight(),destinationColor(destination).darker()));gg.fillRect(0,0,getWidth(),getHeight());}
            gg.dispose();
        }
    }

    // ------ Authentication --------------------------------------------------
    private JPanel buildAuthScreen() {
        JPanel screen=new JPanel(new GridLayout(1,2));screen.setBackground(WHITE);
        JPanel illustration=new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D gg=(Graphics2D)g.create();gg.setPaint(new GradientPaint(0,0,new Color(11,36,65),getWidth(),getHeight(),new Color(5,89,107)));
                gg.fillRect(0,0,getWidth(),getHeight());
                BufferedImage image=TravelPhotos.get("aswan");
                if(image!=null) {
                    TravelPhotos.drawCover(gg,image,0,0,getWidth(),getHeight());
                    gg.setPaint(new GradientPaint(0,0,new Color(7,25,46,232),getWidth(),getHeight(),new Color(8,39,60,178)));
                    gg.fillRect(0,0,getWidth(),getHeight());
                } else {
                    gg.setColor(new Color(255,255,255,13));
                    for(int i=0;i<8;i++)gg.fillOval(-140+i*100,180+i*36,360,360);
                    gg.setColor(new Color(255,255,255,19));gg.fillOval(getWidth()-310,130,470,470);
                }
                gg.dispose();super.paintComponent(g);
            }
        };
        illustration.setOpaque(false);illustration.setBorder(new EmptyBorder(60,67,60,55));
        JPanel story=vbox();left(story,label("◈  N O M A D",28,true,WHITE));gap(story,8);
        left(story,label("DISCOVER MORE  /  TRAVEL BETTER",11,true,new Color(113,220,206)));
        story.add(Box.createVerticalGlue());
        left(story,label("Your next great",45,true,WHITE));left(story,label("story starts here.",45,true,WHITE));gap(story,23);
        JLabel text=label("Explore destinations. Plan the details. Book with confidence.",16,false,new Color(200,224,235));left(story,text);
        gap(story,35);
        Scenic art=new Scenic("Explore Egypt");art.setPreferredSize(new Dimension(300,180));art.setMaximumSize(new Dimension(10000,180));left(story,art);
        story.add(Box.createVerticalGlue());left(story,label("SW301   •   TEAM 118   •   JAVA DESKTOP APPLICATION",11,false,new Color(166,196,209)));
        illustration.add(story,BorderLayout.CENTER);
        screen.add(illustration);
        JPanel right=new JPanel(new GridBagLayout());right.setBackground(WHITE);
        JPanel form=vbox();form.setPreferredSize(new Dimension(400,635));
        left(form,label("WELCOME BACK",12,true,TEAL));gap(form,13);left(form,label("Sign in to NOMAD",35,true,INK));gap(form,8);
        left(form,label("Your trips, stays and plans — all in one place.",14,false,MID));gap(form,36);
        loginEmail=input("");loginPassword=password();
        left(form,field("Email address",loginEmail));gap(form,19);left(form,field("Password",loginPassword));gap(form,12);
        loginError=label(" ",12,false,RED);left(form,loginError);gap(form,15);
        JButton signIn=button("Sign in  →",true);signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE,48));left(form,signIn);gap(form,20);
        JPanel registerRow=row(8);registerRow.add(label("New to NOMAD?",13,false,MID));
        JButton create=link("Create an account");registerRow.add(create);left(form,registerRow);gap(form,33);
        JPanel demos=vbox();demos.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINE,1,true),new EmptyBorder(15,18,15,18)));
        left(demos,label("TRY THE DEMO",11,true,TEAL));gap(demos,10);
        left(demos,label("Traveler:  demo@nomad.app  /  Demo123!",12,false,INK));gap(demos,5);
        left(demos,label("Admin:     admin@nomad.app  /  Admin123!",12,false,INK));gap(demos,10);
        JPanel shortcuts=row(9);JButton travelerDemo=button("Use traveler",false);JButton adminDemo=button("Use admin",false);
        shortcuts.add(travelerDemo);shortcuts.add(adminDemo);left(demos,shortcuts);left(form,demos);
        right.add(form);screen.add(right);
        signIn.addActionListener(e->login());loginPassword.addActionListener(e->login());
        create.addActionListener(e->register());
        travelerDemo.addActionListener(e->{loginEmail.setText("demo@nomad.app");loginPassword.setText("Demo123!");login();});
        adminDemo.addActionListener(e->{loginEmail.setText(ADMIN_EMAIL);loginPassword.setText(ADMIN_PASS);login();});
        return screen;
    }
    private static JButton link(String text) {
        JButton b=new JButton(text);b.setForeground(TEAL);b.setFont(BOLD);b.setContentAreaFilled(false);b.setBorderPainted(false);b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;
    }
    private void login() {
        try {
            String email=loginEmail.getText().trim();String pw=new String(loginPassword.getPassword());
            if(email.equalsIgnoreCase(ADMIN_EMAIL) && pw.equals(ADMIN_PASS)){admin=true;user=null;}
            else {user=accounts.login(email,pw);admin=false;}
            loginError.setText(" ");refreshAll();rootCards.show(root,"app");navigate("Overview");
            loginPassword.setText("");
        } catch(RuntimeException ex){loginError.setText(ex.getMessage());}
    }
    private void register() {
        JTextField name=input("");JTextField email=input("");JPasswordField pass=password();
        if(!formDialog("Create an account", "Plan your next trip with NOMAD", new String[]{"Full name","Email address","Password (6+ characters)"},new JComponent[]{name,email,pass}))return;
        action(()->{user=accounts.register(name.getText(),email.getText(),new String(pass.getPassword()));admin=false;save();refreshAll();rootCards.show(root,"app");navigate("Overview");});
    }
    private void logout(){user=null;admin=false;loginEmail.setText("");loginPassword.setText("");rootCards.show(root,"auth");}

    // ------ Application shell ----------------------------------------------
    private JPanel buildAppShell() {
        JPanel shell=new JPanel(new BorderLayout());shell.setBackground(SKY);
        JPanel side=new JPanel(new BorderLayout());side.setBackground(NAV);side.setPreferredSize(new Dimension(250,0));side.setBorder(new EmptyBorder(29,15,25,15));
        JPanel menu=vbox();JLabel logo=label("◈  NOMAD",26,true,WHITE);logo.setBorder(new EmptyBorder(0,12,0,0));left(menu,logo);gap(menu,5);
        JLabel logoTag=label("TRAVEL PLANNER",10,true,new Color(111,205,199));logoTag.setBorder(new EmptyBorder(0,13,0,0));left(menu,logoTag);gap(menu,52);
        JLabel workspace=label("WORKSPACE",11,true,new Color(129,156,184));workspace.setBorder(new EmptyBorder(0,13,0,0));left(menu,workspace);gap(menu,15);
        for(String item:new String[]{"Overview","Destinations","My Trips","My Bookings","Admin"}){
            String icon=switch(item){case "Overview"->"⌂";case "Destinations"->"✦";case "My Trips"->"▦";case "My Bookings"->"▣";default->"⚙";};
            JButton b=new JButton(icon+"    "+item);b.setHorizontalAlignment(SwingConstants.LEFT);b.setForeground(new Color(180,198,219));
            b.setBackground(NAV);b.setFont(BOLD);b.setFocusPainted(false);b.setBorderPainted(false);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,49));
            b.setBorder(new EmptyBorder(13,18,13,12));b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e->navigate(item));nav.put(item,b);left(menu,b);gap(menu,5);
        }
        side.add(menu,BorderLayout.NORTH);
        JPanel profile=vbox();profile.setBorder(new EmptyBorder(0,13,0,0));left(profile,sideUser);gap(profile,6);left(profile,sideRole);gap(profile,17);
        JButton out=button("Sign out  ↗",new Color(34,56,81),WHITE);out.addActionListener(e->logout());left(profile,out);side.add(profile,BorderLayout.SOUTH);
        shell.add(side,BorderLayout.WEST);
        JPanel center=new JPanel(new BorderLayout());center.setBackground(SKY);
        JPanel top=new JPanel(new BorderLayout());top.setBackground(WHITE);top.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,LINE),new EmptyBorder(19,35,19,35)));
        top.add(label("NOMAD  /  TRAVEL WORKSPACE",12,true,INK),BorderLayout.WEST);
        top.add(userLabel,BorderLayout.EAST);center.add(top,BorderLayout.NORTH);
        content.setOpaque(false);center.add(content,BorderLayout.CENTER);shell.add(center,BorderLayout.CENTER);
        return shell;
    }
    private void navigate(String name) {
        if(admin && !name.equals("Admin") && name.equals("My Trips")) {notice("Traveler features are available in traveler mode.");return;}
        if(admin && name.equals("My Bookings")){notice("Bookings are managed by travelers in this demo.");return;}
        if(!admin && name.equals("Admin")){notice("The admin workspace requires an admin login.");return;}
        active=name;for(var ent:nav.entrySet()){boolean selected=ent.getKey().equals(name);ent.getValue().setBackground(selected?new Color(37,65,99):NAV);ent.getValue().setForeground(selected?WHITE:new Color(180,198,219));ent.getValue().setOpaque(true);}
        content.removeAll();content.add(switch(name){case "Destinations"->destinationsPage();case "My Trips"->tripsPage();case "My Bookings"->bookingsPage();case "Admin"->adminPage();default->overviewPage();},"page");
        contentCards.show(content,"page");content.revalidate();content.repaint();
    }
    private void refreshAll() {
        String name=admin?"NOMAD Administrator":user.name;
        userLabel.setText(name+"    •    "+(admin?"ADMIN":"TRAVELER"));sideUser.setText(name);
        sideRole.setText(admin?"ADMINISTRATOR":"TRAVELER ACCOUNT");
        nav.get("Admin").setVisible(admin);nav.get("My Trips").setVisible(!admin);nav.get("My Bookings").setVisible(!admin);
    }
    private JScrollPane scroll(JPanel page){JScrollPane sp=new JScrollPane(page);sp.setBorder(null);sp.getVerticalScrollBar().setUnitIncrement(22);sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);return sp;}
    private JPanel page(String title,String subtitle){
        JPanel p=vbox();p.setBackground(SKY);p.setOpaque(true);p.setBorder(new EmptyBorder(32,39,42,39));
        left(p,label("NOMAD  /  "+active.toUpperCase(Locale.ROOT),11,true,TEAL));gap(p,12);left(p,label(title,30,true,INK));gap(p,7);
        left(p,label(subtitle,14,false,MID));gap(p,29);return p;
    }
    private static JPanel horizontal(Component... components) {
        JPanel r=transparent();r.setLayout(new GridLayout(1,components.length,17,0));for(Component c:components)r.add(c);return r;
    }
    private static JPanel metric(String title,String number,String foot){
        JPanel box=vbox();left(box,label(title.toUpperCase(Locale.ROOT),11,true,MID));gap(box,8);
        left(box,label(number,31,true,INK));gap(box,8);left(box,label(foot,11,false,TEAL));return (JPanel)card(box);
    }
    private static String money(double amount){return "EGP "+String.format(Locale.US,"%,.0f",amount);}
    private String destinationName(int id){try{return destinations.find(id).name;}catch(Exception ignored){return "Unknown";}}
    private String hotelName(int id){try{return hotels.hotel(id).name;}catch(Exception ignored){return "Unknown";}}
    private static void addSection(JPanel container,String title,JComponent body){left(container,label(title,20,true,INK));gap(container,15);body.setMaximumSize(new Dimension(Integer.MAX_VALUE,Integer.MAX_VALUE));left(container,body);gap(container,29);}
    private JScrollPane overviewPage(){
        JPanel p=page(admin?"Your control center":"Good to see you, "+user.name.split(" ")[0]+".",admin?"Keep your destination and hotel catalog up to date.":"A better way to discover, plan and book your next escape.");
        JPanel hero=new JPanel(new BorderLayout(18,0)){
            @Override protected void paintComponent(Graphics g){Graphics2D gg=(Graphics2D)g.create();gg.setClip(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),25,25));
                BufferedImage photo=TravelPhotos.get(admin?"luxor":"cairo");
                if(photo!=null) {
                    TravelPhotos.drawCover(gg,photo,0,0,getWidth(),getHeight());
                    gg.setPaint(new GradientPaint(0,0,new Color(8,28,51,238),getWidth(),0,new Color(5,34,55,65)));
                    gg.fillRect(0,0,getWidth(),getHeight());
                } else {
                    gg.setPaint(new GradientPaint(0,0,new Color(16,51,85),getWidth(),getHeight(),new Color(9,121,119)));
                    gg.fillRect(0,0,getWidth(),getHeight());gg.setColor(new Color(255,255,255,18));gg.fillOval(getWidth()-260,-110,420,420);
                }
                gg.dispose();super.paintComponent(g);}
        };hero.setOpaque(false);hero.setBorder(new EmptyBorder(30,32,30,32));hero.setMaximumSize(new Dimension(Integer.MAX_VALUE,220));
        JPanel caption=vbox();left(caption,label("THE WORLD IS WAITING",11,true,new Color(124,236,218)));gap(caption,12);
        left(caption,label(admin?"Manage the journey.":"Make room for adventure.",28,true,WHITE));gap(caption,10);
        left(caption,label(admin?"Manage listings, prices and room inventory.":"Explore inspiring places and turn ideas into plans.",14,false,new Color(210,235,236)));gap(caption,20);
        JButton call=button(admin?"Manage listings  →":"Explore destinations  →",WHITE,INK);call.addActionListener(e->navigate(admin?"Admin":"Destinations"));left(caption,call);hero.add(caption,BorderLayout.WEST);
        left(p,hero);gap(p,25);
        int tripCount=admin?data.trips.size():trips.forTraveler(user.id).size();
        int bookCount=admin?(int)data.bookings.stream().filter(b->"CONFIRMED".equals(b.status)).count():(int)bookings.forTraveler(user.id).stream().filter(b->"CONFIRMED".equals(b.status)).count();
        JPanel metrics=horizontal(metric("Destinations",""+destinations.getAll().size(),"Places to discover"),metric(admin?"Total trips":"My trips",""+tripCount,"Planned itineraries"),metric(admin?"Active bookings":"My bookings",""+bookCount,"Confirmed reservations"));
        metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE,150));left(p,metrics);gap(p,30);
        left(p,label("Featured destinations",20,true,INK));gap(p,15);
        List<Destination> ds=destinations.getAll();JPanel listing=transparent();listing.setLayout(new GridLayout(1,3,17,0));
        for(int i=0;i<Math.min(3,ds.size());i++) {Destination d=ds.get(i);JPanel container=new Surface(WHITE,20);container.setLayout(new BorderLayout());container.setBorder(new EmptyBorder(9,9,11,9));
            Scenic art=new Scenic(d.name);art.setPreferredSize(new Dimension(220,125));container.add(art,BorderLayout.CENTER);
            JLabel sub=label("Explore  →",12,true,TEAL);sub.setBorder(new EmptyBorder(12,10,3,0));container.add(sub,BorderLayout.SOUTH);
            container.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));container.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){navigate("Destinations");}});listing.add(container);
        }while(listing.getComponentCount()<3)listing.add(transparent());listing.setMaximumSize(new Dimension(Integer.MAX_VALUE,220));left(p,listing);
        gap(p,25);return scroll(p);
    }

    // ------ Destination catalog --------------------------------------------
    private JScrollPane destinationsPage(){
        JPanel p=page("Explore destinations","Find your next escape and see where you can stay.");
        JPanel searchBox=row(12);JTextField query=input(searchValue);query.setPreferredSize(new Dimension(450,47));
        JButton search=button("Search  →",true);searchBox.add(query);searchBox.add(search);left(p,searchBox);gap(p,24);
        JPanel results=transparent();results.setLayout(new GridLayout(0,3,16,18));destinationResults=results;
        Runnable update=()->populateDestinations(results,query.getText());search.addActionListener(e->{searchValue=query.getText();update.run();});
        query.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){update.run();}public void removeUpdate(DocumentEvent e){update.run();}public void changedUpdate(DocumentEvent e){update.run();}});
        update.run();left(p,results);gap(p,25);return scroll(p);
    }
    private void populateDestinations(JPanel results,String q){results.removeAll();List<Destination> found=destinations.search(q);if(found.isEmpty()){results.add(label("No destinations found. Try another name.",15,false,MID));}
        for(Destination d:found){Surface card=new Surface(WHITE,18);card.setLayout(new BorderLayout(0,14));card.setBorder(new EmptyBorder(10,10,18,10));
            Scenic image=new Scenic(d.name);image.setPreferredSize(new Dimension(250,154));card.add(image,BorderLayout.NORTH);
            JPanel detail=vbox();detail.setBorder(new EmptyBorder(0,10,0,10));left(detail,label(d.name,19,true,INK));gap(detail,7);
            JLabel desc=label(truncate(d.description,40),12,false,MID);left(detail,desc);gap(detail,15);
            int count=hotels.forDestination(d.id).size();left(detail,label(count+" stays available",12,true,TEAL));gap(detail,12);
            JButton view=button("View hotels  →",false);view.addActionListener(e->showHotels(d));left(detail,view);card.add(detail,BorderLayout.CENTER);results.add(card);
        }results.revalidate();results.repaint();}
    private static String truncate(String s,int len){return s.length()>len?s.substring(0,len-1)+"…":s;}
    private void showHotels(Destination dest){
        List<Hotel> options=hotels.forDestination(dest.id);if(options.isEmpty()){notice("No hotels listed for "+dest.name+" yet.");return;}
        JPanel body=vbox();for(Hotel h:options){JPanel box=new Surface(SKY,14);box.setLayout(new BorderLayout(18,0));box.setBorder(new EmptyBorder(16,17,16,17));
            JPanel copy=vbox();left(copy,label(h.name,17,true,INK));gap(copy,7);left(copy,label(h.location+"  •  "+hotels.forHotel(h.id).size()+" room types",12,false,MID));
            box.add(new PhotoThumb(dest.name),BorderLayout.WEST);
            box.add(copy,BorderLayout.CENTER);
            JButton room=button("View rooms",true);room.addActionListener(e->showRooms(h));box.add(room,BorderLayout.EAST);left(body,box);gap(body,11);
        }showContentDialog("Stays in "+dest.name,"Choose a hotel to explore room options",body,750,570);
    }
    private void showRooms(Hotel hotel){
        JPanel body=vbox();for(Room r:hotels.forHotel(hotel.id)){JPanel row=new Surface(SKY,12);row.setLayout(new BorderLayout());row.setBorder(new EmptyBorder(13,17,13,17));
            JPanel desc=vbox();left(desc,label(r.type,16,true,INK));gap(desc,4);left(desc,label(money(r.pricePerNight)+" / night  •  "+(r.enabled?"Available":"Disabled"),12,false,MID));row.add(desc,BorderLayout.CENTER);
            if(!admin){JButton book=button("Reserve",true);book.setEnabled(r.enabled);book.addActionListener(e->bookRoom(r));row.add(book,BorderLayout.EAST);}left(body,row);gap(body,10);
        }showContentDialog(hotel.name,"Rooms and nightly rates",body,680,510);
    }

    // ------ Trips -----------------------------------------------------------
    private JScrollPane tripsPage(){
        JPanel p=page("My trips","Your upcoming adventures, organized in one place.");JPanel controls=row(12);
        JButton create=button("+  Plan a new trip",true);create.addActionListener(e->createTrip());controls.add(create);left(p,controls);gap(p,23);
        List<Trip> mine=trips.forTraveler(user.id);if(mine.isEmpty())addSection(p,"No trips yet",card(label("Start by creating your first trip.",15,false,MID)));
        for(Trip t:mine){Surface box=new Surface(WHITE,20);box.setLayout(new BorderLayout(18,0));box.setBorder(new EmptyBorder(22,24,22,24));
            JPanel left=vbox();left(left,label(destinationName(t.destinationId),20,true,INK));gap(left,8);
            left(left,label(t.startDate+"  →  "+t.endDate+"    •    "+t.activities.size()+" activities",13,false,MID));gap(left,8);
            left(left,label("TRIP #"+t.id,11,true,TEAL));box.add(new PhotoThumb(destinationName(t.destinationId)),BorderLayout.WEST);box.add(left,BorderLayout.CENTER);
            JPanel actions=row(8);JButton activities=button("Activities",true);activities.addActionListener(e->manageActivities(t));
            JButton edit=button("Edit trip",false);edit.addActionListener(e->editTrip(t));JButton delete=button("Delete",false);delete.addActionListener(e->action(()->{if(confirm("Delete this trip and its activities?")){trips.delete(t.id,user.id);save();navigate("My Trips");}}));
            actions.add(activities);actions.add(edit);actions.add(delete);box.add(actions,BorderLayout.EAST);left(p,box);gap(p,14);
        }return scroll(p);
    }
    private void createTrip(){List<Destination> all=destinations.getAll();if(all.isEmpty()){notice("No destinations have been added yet.");return;}
        JComboBox<Destination> choice=new JComboBox<>(all.toArray(new Destination[0]));JTextField from=input(LocalDate.now().plusDays(7).toString());JTextField to=input(LocalDate.now().plusDays(10).toString());
        if(!formDialog("Plan a new trip","Choose your destination and travel dates",new String[]{"Destination","Start date (YYYY-MM-DD)","End date (YYYY-MM-DD)"},new JComponent[]{choice,from,to}))return;
        action(()->{trips.create(user.id,((Destination)choice.getSelectedItem()).id,LocalDate.parse(from.getText().trim()),LocalDate.parse(to.getText().trim()));save();navigate("My Trips");toast("Trip created successfully.");});
    }
    private void editTrip(Trip trip){
        List<Destination> all=destinations.getAll();
        JComboBox<Destination> choice=new JComboBox<>(all.toArray(new Destination[0]));
        for(int i=0;i<choice.getItemCount();i++)if(choice.getItemAt(i).id==trip.destinationId){choice.setSelectedIndex(i);break;}
        JTextField from=input(trip.startDate.toString());JTextField to=input(trip.endDate.toString());
        if(!formDialog("Edit trip","Change your destination or travel dates",
                new String[]{"Destination","Start date (YYYY-MM-DD)","End date (YYYY-MM-DD)"},
                new JComponent[]{choice,from,to}))return;
        action(()->{
            Destination selected=(Destination)choice.getSelectedItem();
            trips.editTrip(trip.id,user.id,selected.id,LocalDate.parse(from.getText().trim()),LocalDate.parse(to.getText().trim()));
            save();navigate("My Trips");toast("Trip updated successfully.");
        });
    }
    private void manageActivities(Trip trip){
        JPanel list=vbox();
        refreshActivities(trip,list);
        JPanel whole=vbox();left(whole,label("Activities",17,true,INK));gap(whole,12);left(whole,list);gap(whole,19);
        JButton add=button("+  Add activity",true);add.addActionListener(e->{
            JTextField title=input("");JTextField date=input(trip.startDate.toString());
            if(formDialog("New activity","Add a stop to your itinerary",
                    new String[]{"Activity name","Date (YYYY-MM-DD)"},new JComponent[]{title,date})){
                action(()->{
                    trips.addActivity(trip.id,user.id,title.getText(),LocalDate.parse(date.getText().trim()));
                    save();refreshActivities(trip,list);
                });
            }
        });left(whole,add);
        showContentDialog(destinationName(trip.destinationId)+" itinerary",trip.startDate+" to "+trip.endDate,whole,710,580);
        navigate("My Trips"); // Refresh the activity count after closing the itinerary window.
    }
    private void editActivity(Trip trip,Activity activity,JPanel list){
        JTextField name=input(activity.name);JTextField date=input(activity.date.toString());
        if(!formDialog("Edit activity","Update this stop on your itinerary",
                new String[]{"Activity name","Date (YYYY-MM-DD)"},new JComponent[]{name,date}))return;
        action(()->{
            trips.editActivity(trip.id,user.id,activity.id,name.getText(),LocalDate.parse(date.getText().trim()));
            save();refreshActivities(trip,list);
        });
    }
    private void refreshActivities(Trip trip,JPanel list){
        list.removeAll();
        if(trip.activities.isEmpty()){left(list,label("No activities yet. Add your first stop below.",14,false,MID));gap(list,12);}
        for(Activity a:trip.activities){
            JPanel item=new Surface(SKY,12);item.setLayout(new BorderLayout(12,0));item.setBorder(new EmptyBorder(12,15,12,15));
            item.add(label(a.date+"    "+a.name,14,false,INK),BorderLayout.CENTER);
            JPanel actions=row(7);
            JButton edit=button("Edit",false);edit.addActionListener(e->editActivity(trip,a,list));actions.add(edit);
            JButton remove=button("Remove",false);remove.addActionListener(e->{
                if(confirm("Remove the activity '"+a.name+"'?")){
                    action(()->{trips.removeActivity(trip.id,user.id,a.id);save();refreshActivities(trip,list);});
                }
            });actions.add(remove);
            item.add(actions,BorderLayout.EAST);left(list,item);gap(list,9);
        }
        list.revalidate();list.repaint();
    }

    // ------ Booking ---------------------------------------------------------
    private JScrollPane bookingsPage(){
        JPanel p=page("My bookings","All of your stays and reservations at a glance.");
        JButton newBooking=button("+  Book a stay",true);newBooking.addActionListener(e->navigate("Destinations"));left(p,newBooking);gap(p,24);
        List<Booking> my=bookings.forTraveler(user.id);if(my.isEmpty())addSection(p,"No bookings yet",card(label("Explore destinations to book your first stay.",14,false,MID)));
        for(Booking b:my){Room r=hotels.room(b.roomId);Hotel h=hotels.hotel(r.hotelId);
            Surface box=new Surface(WHITE,20);box.setLayout(new BorderLayout(12,0));box.setBorder(new EmptyBorder(22,24,22,24));
            JPanel text=vbox();left(text,label(h.name,19,true,INK));gap(text,8);
            left(text,label(r.type+"  •  "+b.checkIn+"  →  "+b.checkOut,13,false,MID));gap(text,7);
            long nights=ChronoUnit.DAYS.between(b.checkIn,b.checkOut);left(text,label(money(nights*r.pricePerNight)+"  •  Booking #"+b.id,12,true,TEAL));box.add(text,BorderLayout.CENTER);
            JPanel action=vbox();left(action,label(b.status,12,true,"CONFIRMED".equals(b.status)?TEAL:RED));gap(action,9);
            if("CONFIRMED".equals(b.status)){JButton cancel=button("Cancel booking",false);cancel.addActionListener(e->action(()->{if(confirm("Cancel your reservation at "+h.name+"?")){bookings.cancel(b.id,user.id);save();navigate("My Bookings");}}));left(action,cancel);}box.add(action,BorderLayout.EAST);left(p,box);gap(p,14);
        }return scroll(p);
    }
    private void bookRoom(Room room){
        JTextField in=input(LocalDate.now().plusDays(7).toString());JTextField out=input(LocalDate.now().plusDays(9).toString());
        if(!formDialog("Reserve your room",""+room.type+"  •  "+money(room.pricePerNight)+" / night",new String[]{"Check-in (YYYY-MM-DD)","Check-out (YYYY-MM-DD)"},new JComponent[]{in,out}))return;
        action(()->{LocalDate start=LocalDate.parse(in.getText().trim()),end=LocalDate.parse(out.getText().trim());
            long nights=ChronoUnit.DAYS.between(start,end);if(nights<=0)throw new IllegalArgumentException("Check-out must be after check-in.");
            if(!confirm("Confirm "+nights+" night(s) for "+money(room.pricePerNight*nights)+"?"))return;
            bookings.book(user.id,room.id,start,end);save();navigate("My Bookings");toast("Your booking is confirmed!");});
    }

    // ------ Admin -----------------------------------------------------------
    private JScrollPane adminPage(){JPanel p=page("Admin workspace","Manage destinations, hotels, room types and availability.");
        JPanel bar=row(10);JButton addDest=button("+ Destination",true);addDest.addActionListener(e->adminDestination(null));bar.add(addDest);
        JButton addHotel=button("+ Hotel",false);addHotel.addActionListener(e->adminHotel(null));bar.add(addHotel);left(p,bar);gap(p,25);
        addSection(p,"Destinations",tableCard(new String[]{"ID","DESTINATION","DESCRIPTION"},data.destinations.stream().map(d->new Object[]{d.id,d.name,d.description}).toArray(Object[][]::new),
            new String[]{"Edit","Remove"},(action,id)->{Destination d=destinations.find(id);if(action.equals("Edit"))adminDestination(d);else if(confirm("Remove "+d.name+"?"))doAction(()->destinations.remove(id),"Admin");}));
        addSection(p,"Hotels",tableCard(new String[]{"ID","HOTEL","LOCATION","DESTINATION"},data.hotels.stream().map(h->new Object[]{h.id,h.name,h.location,destinationName(h.destinationId)}).toArray(Object[][]::new),
            new String[]{"Edit","Rooms","Remove"},(action,id)->{Hotel h=hotels.hotel(id);switch(action){case "Edit"->adminHotel(h);case "Rooms"->adminRooms(h);case "Remove"->{if(confirm("Remove "+h.name+"?"))doAction(()->hotels.removeHotel(id),"Admin");}}}));
        return scroll(p);
    }
    private interface RowAction{void apply(String action,int id);}
    private JComponent tableCard(String[] headers,Object[][] rows,String[] ops,RowAction handler){
        JPanel block=new JPanel(new BorderLayout(0,14));block.setOpaque(false);
        DefaultTableModel model=new DefaultTableModel(rows,headers){@Override public boolean isCellEditable(int row,int col){return false;}};
        JTable table=new JTable(model);table.setFont(BODY);table.setForeground(INK);table.setRowHeight(44);table.setShowGrid(false);table.setIntercellSpacing(new Dimension(0,0));table.setSelectionBackground(LIGHT_TEAL);table.setSelectionForeground(INK);
        table.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));table.getTableHeader().setBackground(SKY);table.getTableHeader().setForeground(MID);table.getTableHeader().setPreferredSize(new Dimension(0,40));
        JScrollPane sc=new JScrollPane(table);sc.setBorder(new LineBorder(LINE));sc.setPreferredSize(new Dimension(800,Math.max(105,Math.min(320,rows.length*44+42))));block.add(sc,BorderLayout.CENTER);
        JPanel btns=row(9);for(String op:ops){JButton b=button(op,false);b.addActionListener(e->{int ix=table.getSelectedRow();if(ix<0){notice("Select a row first.");return;}handler.apply(op,((Number)table.getValueAt(ix,0)).intValue());});btns.add(b);}block.add(btns,BorderLayout.SOUTH);return card(block);
    }
    private void adminDestination(Destination existing){JTextField name=input(existing==null?"":existing.name);JTextField desc=input(existing==null?"":existing.description);
        if(!formDialog(existing==null?"Add destination":"Edit destination","Visible in the destination catalog",new String[]{"Name","Description"},new JComponent[]{name,desc}))return;
        doAction(()->{if(existing==null)destinations.add(name.getText(),desc.getText());else destinations.edit(existing.id,name.getText(),desc.getText());},"Admin");}
    private void adminHotel(Hotel existing){List<Destination> ds=destinations.getAll();if(ds.isEmpty()){notice("Add a destination first.");return;}
        JComboBox<Destination> dest=new JComboBox<>(ds.toArray(new Destination[0]));if(existing!=null)for(Destination d:ds)if(d.id==existing.destinationId)dest.setSelectedItem(d);
        JTextField name=input(existing==null?"":existing.name);JTextField loc=input(existing==null?"":existing.location);
        if(!formDialog(existing==null?"Add hotel":"Edit hotel","Keep hotel listings accurate",new String[]{"Destination","Hotel name","Location"},new JComponent[]{dest,name,loc}))return;
        doAction(()->{if(existing==null)hotels.addHotel(((Destination)dest.getSelectedItem()).id,name.getText(),loc.getText());else hotels.editHotel(existing.id,name.getText(),loc.getText());},"Admin");}
    private void adminRooms(Hotel hotel){JPanel body=vbox();for(Room r:hotels.forHotel(hotel.id)){JPanel line=row(11);line.add(label(r.type+"  •  "+money(r.pricePerNight)+"  •  "+(r.enabled?"Enabled":"Disabled"),13,false,INK));
        JButton edit=button("Edit",false);edit.addActionListener(e->adminEditRoom(r));line.add(edit);
        JButton delete=button("Remove",false);delete.addActionListener(e->{if(confirm("Remove this room?"))doAction(()->hotels.removeRoom(r.id),"Admin");});line.add(delete);left(body,line);gap(body,13);}
        JButton add=button("+ Add a room",true);add.addActionListener(e->adminAddRoom(hotel));left(body,add);showContentDialog(hotel.name+" rooms","Manage room types, rates and visibility",body,780,540);}
    private void adminAddRoom(Hotel h){JTextField type=input("");JTextField price=input("1000");
        if(!formDialog("Add room","Set the room type and rate",new String[]{"Room type","Price per night (EGP)"},new JComponent[]{type,price}))return;
        doAction(()->hotels.addRoom(h.id,type.getText(),Double.parseDouble(price.getText())),"Admin");}
    private void adminEditRoom(Room r){JTextField price=input(""+r.pricePerNight);JCheckBox enabled=new JCheckBox("Room is available for bookings",r.enabled);enabled.setFont(BODY);enabled.setOpaque(false);
        if(!formDialog("Edit room","Change nightly rate and availability",new String[]{"Price per night (EGP)","Status"},new JComponent[]{price,enabled}))return;
        doAction(()->hotels.updateRoom(r.id,Double.parseDouble(price.getText()),enabled.isSelected()),"Admin");}

    // ------ Professional dialogs / feedback --------------------------------
    private boolean formDialog(String title,String subtitle,String[] labels,JComponent[] inputs){
        JPanel fields=vbox();for(int i=0;i<inputs.length;i++){JComponent comp=inputs[i];comp.setPreferredSize(new Dimension(420,45));
            if(comp instanceof JComboBox<?> combo){combo.setFont(BODY);combo.setBackground(WHITE);}left(fields,field(labels[i],comp));gap(fields,17);}
        return modal(title,subtitle,fields,true,600,Math.min(700,225+inputs.length*95));
    }
    private void showContentDialog(String title,String subtitle,JPanel body,int width,int height){modal(title,subtitle,body,false,width,height);}
    private boolean modal(String title,String subtitle,JComponent body,boolean canSave,int width,int height){
        JDialog dialog=new JDialog(this,title,true);dialog.setUndecorated(true);dialog.setSize(width,height);dialog.setLocationRelativeTo(this);
        JPanel frame=new Surface(WHITE,22);frame.setLayout(new BorderLayout());frame.setBorder(new LineBorder(LINE,1,true));
        JPanel heading=new JPanel(new BorderLayout(10,4));heading.setBackground(WHITE);heading.setBorder(new EmptyBorder(27,31,20,31));
        JPanel texts=vbox();left(texts,label(title,25,true,INK));gap(texts,8);left(texts,label(subtitle,13,false,MID));heading.add(texts,BorderLayout.WEST);
        JButton close=button("✕",false);close.addActionListener(e->dialog.dispose());heading.add(close,BorderLayout.EAST);frame.add(heading,BorderLayout.NORTH);
        JScrollPane sc=new JScrollPane(body);sc.setBorder(null);sc.getVerticalScrollBar().setUnitIncrement(18);sc.getViewport().setBackground(WHITE);
        JPanel container=new JPanel(new BorderLayout());container.setBackground(WHITE);container.setBorder(new EmptyBorder(5,31,13,31));container.add(sc);frame.add(container,BorderLayout.CENTER);
        final boolean[] accepted={false};JPanel foot=new JPanel(new FlowLayout(FlowLayout.RIGHT,12,10));foot.setBackground(WHITE);foot.setBorder(new EmptyBorder(5,20,17,20));
        JButton cancel=button(canSave?"Cancel":"Close",false);cancel.addActionListener(e->dialog.dispose());foot.add(cancel);
        if(canSave){JButton saveBtn=button("Save changes  →",true);saveBtn.addActionListener(e->{accepted[0]=true;dialog.dispose();});foot.add(saveBtn);dialog.getRootPane().setDefaultButton(saveBtn);}
        frame.add(foot,BorderLayout.SOUTH);dialog.setContentPane(frame);dialog.setVisible(true);return accepted[0];
    }
    private void notice(String message){feedback("Notice",message,false);}
    private void toast(String message){feedback("All set!",message,false);}
    private void feedback(String title,String message,boolean ignored){
        JPanel body=vbox();left(body,label("◈  "+message,14,false,INK));modal(title,"NOMAD Travel Planner",body,false,Math.max(480,Math.min(710,message.length()*9)),260);
    }
    private boolean confirm(String text){
        JPanel panel=vbox();left(panel,label(text,14,false,INK));return modal("Please confirm","This action will update your saved data.",panel,true,560,275);
    }
    private void save(){data.save(Paths.get("data","travel.ser"));}
    private void action(Runnable change){try{change.run();}catch(Exception ex){notice(ex.getMessage()==null?"Something went wrong.":ex.getMessage());}}
    private void doAction(Runnable change,String screen){action(()->{change.run();save();navigate(screen);toast("Changes saved successfully.");});}
}
