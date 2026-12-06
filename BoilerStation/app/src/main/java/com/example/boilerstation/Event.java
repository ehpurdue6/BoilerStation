package com.example.boilerstation;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDateTime;
import java.time.chrono.ChronoLocalDateTime;

public class Event {
    String name; public String getName() { return name; }
    int id; public int getId() { return id; }
    String organization; public String getOrganization() { return organization; }
    int organizationId; public int getOrganizationId() { return organizationId; }
    String theme; public String getTheme() { return theme; }
    String location; public String getLocation() { return location; }
    String building; // location: variable contains building and room
    String room; // location: will be split into this and prior
    double latitude; public double getLatitude() { return latitude; }
    double longitude; public double getLongitude() { return longitude; }
    Time time; public Time getTime() { return time; }
    Date date; public Date getDate() { return date; }
    Time endTime; public Time getEndTime() { return endTime; }
    Date endDate; public Date getEndDate() { return endDate; }
    public Event(String Json) {
        /*
         * Sorts through all data in the event's JSON entry.
         * Sifts variable values using relevant keywords.
         */
        if(Json.charAt(Json.length()-1) == '■') {
            String[] temp = Json.split("■");
            name = temp[0];
            id = Integer.parseInt(temp[1]);
            organization = temp[2];
            organizationId = Integer.parseInt(temp[3]);
            theme = temp[4];
            location = temp[5];
            latitude = Double.parseDouble(temp[6]);
            longitude = Double.parseDouble(temp[7]);
            date = Date.valueOf(temp[8]);
            time = Time.valueOf(temp[9]);
            endDate = Date.valueOf(temp[10]);
            endTime = Time.valueOf(temp[11]);
        }
        name = Json.split("\"name\":\"")[1].split("\"")[0];
        id = Integer.parseInt(Json.split("\"id\":\"")[1].split("\"")[0]);
        organization = Json.split("organizationName\":\"")[1].split("\"")[0];
        organizationId = Integer.parseInt(Json.split("organizationId\":")[1].split(",")[0]);
        theme = Json.split("theme\":\"")[1].split("\"")[0];
        location = Json.split("location\":\"")[1].split("\"")[0];
        try {
            String[] tempDate = Json.split("startsOn\":\"")[1].split("T")[0].split("-");
            date = new Date(Integer.parseInt(tempDate[0])-1900, Integer.parseInt(tempDate[1])-1, Integer.parseInt(tempDate[2]));
            tempDate = Json.split("endsOn\":\"")[1].split("T")[0].split("-");
            endDate = new Date(Integer.parseInt(tempDate[0])-1900, Integer.parseInt(tempDate[1])-1, Integer.parseInt(tempDate[2]));
            tempDate = Json.split("startsOn\":\"")[1].split("T")[1].split("\\+")[0].split(":");
            time = new Time(Integer.parseInt(tempDate[0]), Integer.parseInt(tempDate[1]), 0);
            tempDate = Json.split("endsOn\":\"")[1].split("T")[1].split("\\+")[0].split(":");
            endTime = new Time(Integer.parseInt(tempDate[0]), Integer.parseInt(tempDate[1]), 0);
        } catch (Exception e) {
            //name = "ERROR"; // TODO Make this an actual error throw
        }
        try {
            latitude = Double.parseDouble(Json.split("\"latitude\":\"")[1].split("\"")[0]);
            longitude = Double.parseDouble(Json.split("\"longitude\":\"")[1].split("\"")[0]);
        } catch (Exception e) {
            if (!setLatitudeAndLongitudeByBuilding(location.split(" ")[0].split(",")[0])) {
                if (!setLatitudeAndLongitudeByContained(location)) {
                    latitude = -1;
                    longitude = -1;
                } } }
    }
    public Event(String fileLine, String regex) {
        String[] data = fileLine.split("■");
        name = data[0];
        id = Integer.parseInt(data[1]);
        organization = data[2];
        organizationId = Integer.parseInt(data[3]);
        theme = data[4];
        location = data[5];
        latitude = Double.parseDouble(data[6]);
        longitude = Double.parseDouble(data[7]);
        String[] temp = data[8].split("-");
        date = new Date(Integer.parseInt(temp[0]),
                Integer.parseInt(temp[1]),
                Integer.parseInt(temp[2]));
        temp = data[9].split(":");
        time = new Time(Integer.parseInt(temp[0]),
                    Integer.parseInt(temp[1]),
                    Integer.parseInt(temp[2]) );
        temp = data[10].split("-");
        endDate = new Date(Integer.parseInt(temp[0]),
                Integer.parseInt(temp[1]),
                Integer.parseInt(temp[2]));
        temp = data[11].split(":");
        endTime = new Time(Integer.parseInt(temp[0]),
                Integer.parseInt(temp[1]),
                Integer.parseInt(temp[2]) );

    }
    String ordinalGenerator(int number) {
        String output = "" + number;
        if (output.length() > 1) {
            if (output.charAt(output.length()-2) == '1') {
                return output + "th";
            } }
        if (output.charAt(output.length()-1) == '1') {
            return output + "st";
        } else if (output.charAt(output.length()-1) == '2') {
            return output + "nd";
        } else if (output.charAt(output.length()-1) == '3') {
            return output + "rd";
        } else {
            return output + "th";
        }
    }
    String monthString(int month) {
        switch(month) {
            case (1): return "January";
            case (2): return "February";
            case (3): return "March";
            case (4): return "April";
            case (5): return "May";
            case (6): return "June";
            case (7): return "July";
            case (8): return "August";
            case (9): return "September";
            case (10): return "October";
            case (11): return "November";
            case (12): return "December";
        }
        return "Month Not Found";
    }
    public String getDateAsString() {
        return ordinalGenerator(Integer.parseInt(date.toString().split("-")[2])) +
                " " + monthString(Integer.parseInt(date.toString().split("-")[1])) +
                ", " + Integer.parseInt(date.toString().split("-")[0]);
    }
    public String getTimeAsString() {
        if (time == null) return "null";
        String[] temp = time.toString().split(":");
        if (Integer.parseInt(temp[0]) > 12) {
            return (Integer.parseInt(temp[0]) - 12) + ":" + temp[1] + " PM";
        } else {
            return Integer.parseInt(temp[0]) + ":" + temp[1] + " AM";
        }
    }
    @Override
    public String toString() {
        String placeStr;
        placeStr = location;
        if (latitude != -1) {
            placeStr += "\n      Coordinates: (" +
                    String.format("%.7f",latitude) + ", " +
                    String.format("%.7f",longitude) + ")";
        }
        return (name + " presented by " + organization
                + "\n      " + getDateAsString()) + " at " +
                getTimeAsString() + "\n      Location: " +
                placeStr;
    }
    public boolean stringContains(String container, String contained) {
        return container.toUpperCase().contains(contained.toUpperCase());
    }
    boolean setLatitudeAndLongitudeByContained(String location) {
        if (stringContains(location, "Pine Creek Camp")) {
            latitude = 40.41824987748497;
            longitude = -87.27795393565468;
        } else if (stringContains(location, "Tecumseh")) {
            latitude = 40.60071592482614;
            longitude = -86.76050510413539;
        } else if (stringContains(location, "Armory")) {
            latitude = 40.428065437421594;
            longitude = -86.91633073498924;
        } else if (stringContains(location, "1st Street Towers") ||
                stringContains(location, "First Street Towers")) {
            latitude = 40.4249022366566;
            longitude = -86.9245489043005;
        } else if (stringContains(location, "Grand Prix")) {
            latitude = 40.43829568322467;
            longitude = -86.9438504172622;
        } else if (stringContains(location, "Memorial Mall")) {
            latitude = 40.425045982369355;
            longitude = -86.91433494021761;
        } else if (stringContains(location, "Eagle Creek Sailing Club")) {
            latitude = 39.83428012799717;
            longitude = -86.32054639571143;
        } else if (stringContains(location, "Chipotle")) {
            latitude = 40.42364505376195;
            longitude = -86.90717587759993;
        } else if (stringContains(location, "Northwest Recreation Fields") ||
                stringContains(location, "Northwest Recreational Fields")) {
            latitude = 40.44076608291449;
            longitude = -86.93722575930005;
        } else if (stringContains(location, "Corec")
                || stringContains(location, "Co-rec")
                || stringContains(location, "France A. C")) {
            latitude = 40.42840501106635;
            longitude = -86.92232341779429;
        } else if (stringContains(location, "Natatorium")
                || stringContains(location, "IUI Gymnasium")) {
            latitude = 39.77077832710065;
            longitude = -86.17505430619111;
        } else if (stringContains(location, "Turkey Run")) {
            latitude = 39.89141671570858;
            longitude = -87.20116892524754;
        } else if (stringContains(location, "Rise On Chauncey")) {
            latitude = 40.422803353994155;
            longitude = -86.90685514663053;
        } else if (stringContains(location, "Studio B")) {
            latitude = 40.45224635897829;
            longitude = -86.91305881469948;
        } else if (stringContains(location, "Turning Point Academy")
                || stringContains(location, "Turning Pointe Academy")) {
            latitude = 40.45224635897829;
            longitude = -86.91305881469948;
        } else if (stringContains(location, "Dos Amigos")) {
            latitude = 40.423338229776554;
            longitude = -86.8991910589711;
        } else if (stringContains(location, "Baptist Student Foundation")) {
            latitude = 40.426486498143795;
            longitude = -86.91889979347519;
        } else if (stringContains(location, "Class of 1950")) {
            latitude = 40.4263671950073;
            longitude = -86.91505971053213;
        } else if (stringContains(location, "Wetherill")) {
            latitude = 40.426472875404926;
            longitude = -86.91305962657174;
        } else if (stringContains(location, "Centennial Mall")) {
            latitude = 40.42719345587852;
            longitude = -86.91375112574318;
        } else if (stringContains(location, "Hampton Hall")) {
            latitude = 40.43018032029219;
            longitude = -86.91484021806069;
        } else if (stringContains(location, "Forney")) {
            latitude = 40.429587439769826;
            longitude = -86.91392277731732;
        } else if (stringContains(location, "University Hall")) {
            latitude = 40.4255493124546;
            longitude = -86.9163150788823;
        } else if (stringContains(location, "Engineering Fountain")
                || stringContains(location, "Purdue's Campus")
                || stringContains(location, "Purdue Mall Fountain")
                || stringContains(location, "Purdue Mall- Fountain")) {
            latitude = 40.42867748798781;
            longitude = -86.91382497064222;
        } else if (stringContains(location, "Clapping Circle")) {
            latitude = 40.425813926322775;
            longitude = -86.91186137946326;
        } else if (stringContains(location, "Purdue Memorial Union")) {
            latitude = 40.424903554404445;
            longitude = -86.91051411779884;
        } else return false;
        return true;
    }
    boolean setLatitudeAndLongitudeByBuilding(String building) {
        building = building.toUpperCase();
        if (building.equals("CREC") || building.equals("COREC") || building.equals("CO-REC") || building.equals("AQUA")) {
            latitude = 40.42840501106635;
            longitude = -86.92232341779429;
        } else if (building.equals("WALC") || building.equals("WILMETH")) {
            latitude = 40.42747870732939;
            longitude = -86.91322774398164;
        } else if (building.equals("LILY")) {
            latitude = 40.42361481998694;
            longitude = -86.91773898340479;
        } else if (building.equals("LSA")) {
            latitude = 40.42260568713133;
            longitude = -86.91762866827514;
        } else if (building.equals("LSPS")) {
            latitude = 40.42314998732068;
            longitude = -86.91881955113881;
        } else if (building.equals("CRTN")) {
            latitude = 40.42112626924271;
            longitude = -86.91921328630295;
        } else if (building.equals("LOLC")) {
            latitude = 40.42076202058151;
            longitude = -86.91868698545652;
        } else if (building.equals("GRS")) {
            latitude = 40.42285763759692;
            longitude = -86.91982570908439;
        } else if (building.equals("SOIL")) {
            latitude = 40.42128896634684;
            longitude = -86.92025312916982;
        } else if (building.equals("HOCK")) {
            latitude = 40.42115578317474;
            longitude = -86.9211535810764;
        } else if (building.equals("HLAB")) {
            latitude = 40.42210651994264;
            longitude = -86.91983763361449;
        } else if (building.equals("HERL")) {
            latitude = 40.422935293567114;
            longitude = -86.92096801210566;
        } else if (building.equals("MJIS")) {
            latitude = 40.422190264087064;
            longitude = -86.92112353397972;
        } else if (building.equals("DLR")) {
            latitude = 40.42113332157566;
            longitude = -86.92246249908224;
        } else if (building.equals("FLEX")) {
            latitude = 40.42162699065515;
            longitude = -86.92362454832484;
        } else if (building.equals("PVAB")) {
            latitude = 40.420242535266816;
            longitude = -86.92402687967002;
        } else if (building.equals("TERY")) {
            latitude = 40.42227224330857;
            longitude = -86.92225125726287;
        } else if (building.equals("MANN")) {
            latitude = 40.42302366897894;
            longitude = -86.92266968187845;
        } else if (building.equals("MRGN")) {
            latitude = 40.42383848076564;
            longitude = -86.92286233038953;
        } else if (building.equals("BIND")) {
            latitude = 40.42291089436277;
            longitude = -86.9234173385561;
        } else if (building.equals("ADPC")) {
            latitude = 40.42391799329326;
            longitude = -86.92363392601067;
        } else if (building.equals("ADPB")) {
            latitude = 40.42391971728725;
            longitude = -86.92467960382635;
        } else if (building.equals("ADPA")) {
            latitude = 40.42397893175091;
            longitude = -86.92520799901261;
        } else if (building.equals("CONV")) {
            latitude = 40.423777761272994;
            longitude = -86.927153708542;
        } else if (building.equals("CONT")) {
            latitude = 40.423881510903065;
            longitude = -86.9281510667514;
        } else if (building.equals("MRDH")) {
            latitude = 40.42634000472446;
            longitude = -86.9232786628543;
        } else if (building.equals("SMLY")) {
            latitude = 40.427026047868395;
            longitude = -86.92317673890975;
        } else if (building.equals("MRDS")) {
            latitude = 40.42560495073354;
            longitude = -86.92333230703566;
        } else if (building.equals("SHRV")) {
            latitude = 40.42680145118845;
            longitude = -86.92505428523306;
        } else if (building.equals("ERHT")) {
            latitude = 40.425890806025336;
            longitude = -86.92500064105171;
        } else if (building.equals("FSTW")) {
            latitude = 40.42489103223256;
            longitude = -86.9253960365866;
        } else if (building.equals("FSTC")) {
            latitude = 40.42492988313203;
            longitude = -86.92454757582618;
        } else if (building.equals("FSTE")) {
            latitude = 40.42489103223256;
            longitude = -86.92378204732051;
        } else if (building.equals("FWLR")) {
            latitude = 40.424851264054;
            longitude = -86.92227406850857;
        } else if (building.equals("HNLY")) {
            latitude = 40.42469822039509;
            longitude = -86.92280132559378;
        } else if (building.equals("HILL")) {
            latitude = 40.4267402134633;
            longitude = -86.92661919891458;
        } else if (building.equals("SH")) {
            latitude = 40.42575291398987;
            longitude = -86.9269204567387;
        } else if (building.equals("MCUT")) {
            latitude = 40.425071377492685;
            longitude = -86.92803816354119;
        } else if (building.equals("HARR")) {
            latitude = 40.42503383863709;
            longitude = -86.9268888189598;
        } else if (building.equals("JWST")) {
            latitude = 40.42702048162529;
            longitude = -86.92964269405786;
        } else if (building.equals("PHYS")) {
            latitude = 40.43026390643613;
            longitude = -86.91331214611523;
        } else if (building.equals("MSEE")) {
            latitude = 40.429351125839496;
            longitude = -86.91264109887827;
        } else if (building.equals("PUSH")) {
            latitude = 40.430430274399434;
            longitude = -86.91606760818247;
        } else if (building.equals("RHPH")) {
            latitude = 40.42982758535784;
            longitude = -86.91591056184254;
        } else if (building.equals("JNSN")) {
            latitude = 40.429373431522464;
            longitude = -86.9155702876002;
        } else if (building.equals("DSAI")) {
            latitude = 40.428965522909124;
            longitude = -86.91483984581775;
        } else if (building.equals("CHAS")) {
            latitude = 40.42862074106585;
            longitude = -86.91558623611138;
        } else if (building.equals("AR")) {
            latitude = 40.42806471593485;
            longitude = -86.9162624529565;
        } else if (building.equals("ELLT") || building.equals("HOVD")) {
            latitude = 40.427892322932415;
            longitude = -86.91497062360322;
        } else if (building.equals("PSYC")) {
            latitude = 40.42703925656621;
            longitude = -86.91497250646637;
        } else if (building.equals("HAAS")) {
            latitude = 40.42680247959246;
            longitude = -86.91634944403418;
        } else if (building.equals("MATH")) {
            latitude = 40.426190320612946;
            longitude = -86.91575011584024;
        } else if (building.equals("SC")) {
            latitude = 40.42648196307924;
            longitude = -86.914392144364;
        } else if (building.equals("POTR")) {
            latitude = 40.42752732623491;
            longitude = -86.91238828053228;
        } else if (building.equals("KNOY")) {
            latitude = 40.42771925228734;
            longitude = -86.91118665088963;
        } else if (building.equals("BALY")) {
            latitude = 40.42724147790431;
            longitude = -86.91003866542941;
        } else if (building.equals("UC")) {
            latitude = 40.42613890867002;
            longitude = -86.91007889857455;
        } else if (building.equals("GRIS")) {
            latitude = 40.42635738214362;
            longitude = -86.91079504839111;
        } else if (building.equals("LMBS") || building.equals("DUDL")) {
            latitude = 40.427194516991584;
            longitude = -86.91165067305829;
        } else if (building.equals("STEW") || building.equals("STEWART")) {
            latitude = 40.42512071043663;
            longitude = -86.91294850430221;
        } else if (building.equals("HIKS")) {
            latitude = 40.42455107489276;
            longitude = -86.9126769383708;
        } else if (building.equals("RAWL") || building.equals("RAWLS")) {
            latitude = 40.42381830997918;
            longitude = -86.91000311741678;
        } else if (building.equals("BHEE")) {
            latitude = 40.42891767675046;
            longitude = -86.91193956012249;
        } else if (building.equals("PMU") || building.equals("PMUC")) {
            latitude = 40.424903554404445;
            longitude = -86.91051411779884;
        } else if (building.equals("BEERING") || building.equals("Beering") ) { // What is the abbreviation for this?
            latitude = 40.42558185910778;
            longitude = -86.91630319527317;
        } else if (building.equals("HAMP")) {
            latitude = 40.430149855582606;
            longitude = -86.91483831450186;
        } else if (building.equals("LYLE")) {
            latitude = 40.420636770764354;
            longitude = -86.91634189331225;
        } else if (building.equals("NLSN")) {
            latitude = 40.421660046899675;
            longitude = -86.91555251337553;
        } else if (building.equals("LYNN")) {
            latitude = 40.42006399069703;
            longitude = -86.91534593630045;
        } else if (building.equals("KRANNERT") || building.equals("KRAN")) {
            latitude = 40.42352937590446;
            longitude = -86.91091510339406;
        } else if (building.equals("ARMS")) {
            latitude = 40.43102627697389;
            longitude = -86.91486090019797;
        } else if (building.equals("KRCH") || building.equals("KRACH")) {
            latitude = 40.427584936793394;
            longitude = -86.9212394535311;
        } else if (building.equals("LMBS")) {
            latitude = 40.42718833118501;
            longitude = -86.91187618389709;
        } else if (building.equals("BRNG")) {
            latitude = 40.42524290710142;
            longitude = -86.9151923328662;
        } else if (building.equals("UNIV")) {
            latitude = 40.4255493124546;
            longitude = -86.9163150788823;
        } else if (building.equals("MJIS")) {
            latitude = 40.42219403599676;
            longitude = -86.92108237546645;
        } else if (building.equals("LWSN") || building.equals("LAWSON")) {
            latitude = 40.427586871444475;
            longitude = -86.91698517731747;
        } else if (building.equals("BIDC") || building.equals("BECHTEL")) {
            latitude = 40.42753742897185;
            longitude = -86.91882565086496;
        } else if (building.equals("DUHME")) {
            latitude = 40.425466993501125;
            longitude = -86.92071742706285;
        } else if (building.equals("CL50")) {
            latitude = 40.4263671950073;
            longitude = -86.91505971053213;
        } else if (building.equals("TREC")) {
            latitude = 40.42856651476449;
            longitude = -86.92426712302975;
        } else if (building.equals("ISGL")) {
            latitude = 40.42547571031129;
            longitude = -86.91878702143657;
        } else if (building.equals("SMTH")) {
            latitude = 40.42350420657468;
            longitude = -86.91682367546412;
        } else if (building.equals("STDM")) {
            latitude = 40.434496402778905;
            longitude = -86.91851520753303;
        } else if (building.equals("BRES")) {
            latitude = 40.43416330411546;
            longitude = -86.91645474434547;
        } else if (building.equals("MACK")) {
            latitude = 40.43333297525753;
            longitude = -86.91613577413402;
        } else if (building.equals("LAMB")) {
            latitude = 40.432240421644;
            longitude = -86.91594439201245;
        } else if (building.equals("MOLL")) {
            latitude = 40.43496934456128;
            longitude = -86.91683112918916;
        } else if (building.equals("KFPC")) {
            latitude = 40.4361775282853;
            longitude = -86.91597877772983;
        } else if (building.equals("SCHO")) {
            latitude = 40.43934604242322;
            longitude = -86.91838471136683;
        } else if (building.equals("HLTP")) {
            latitude = 40.43469302892891;
            longitude = -86.9216235385377;
        } else if (building.equals("CARY") || building.equals("CQNW") || building.equals("CQNE") || 
                  building.equals("CQW") || building.equals("CQE") || building.equals("CQS")) {
            latitude = 40.43208732536646;
            longitude = -86.91791818782185;
        } else if (building.equals("OWEN")) {
            latitude = 40.43226056327858;
            longitude = -86.92061895792668;
        } else if (building.equals("TARK")) {
            latitude = 40.4305397135134;
            longitude = -86.92072516798312;
        } else if (building.equals("WILY")) {
            latitude = 40.42945982894917;
            longitude = -86.92065689008719;
        } else if (building.equals("SCPA")) {
            latitude = 40.43189997619045;
            longitude = -86.9225648051542;
        } else if (building.equals("WDCT")) {
            latitude = 40.42853464587881;
            longitude = -86.92076341423868;
        } else if (building.equals("PKRF")) {
            latitude = 40.42838449806227;
            longitude = -86.91941302918596;
        } else if (building.equals("PKRW")) {
            latitude = 40.427587554023546;
            longitude = -86.92023995037144;
        } else if (building.equals("BCC")) {
            latitude = 40.427460504103834;
            longitude = -86.91938268345594;
        } else if (building.equals("KRCH")) {
            latitude = 40.4275298040898;
            longitude = -86.92147653893095;
        } else if (building.equals("TREC")) {
            latitude = 40.42848319298698;
            longitude = -86.92428178039367;
        } else if (building.equals("DMNT")) {
            latitude = 40.427707153234515;
            longitude = -86.92400661427493;
        } else if (building.equals("BIDC")) {
            latitude = 40.427501596683655;
            longitude = -86.91880893147177;
        } else if (building.equals("HAGL")) {
            latitude = 40.42711467068613;
            longitude = -86.9188392772033;
        } else if (building.equals("LEES")) {
            latitude = 40.42679935303386;
            longitude = -86.9195311617458;
        } else if (building.equals("VAWT")) {
            latitude = 40.42708101355518;
            longitude = -86.9207368691422;
        } else if (building.equals("WARN")) {
            latitude = 40.42645698822575;
            longitude = -86.92071773092955;
        } else if (building.equals("WOOD")) {
            latitude = 40.42632586932707;
            longitude = -86.92150877705207;
        } else if (building.equals("SHLY")) {
            latitude = 40.42610248097924;
            longitude = -86.9207241103342;
        } else if (building.equals("HCRS")) {
            latitude = 40.42596650509975;
            longitude = -86.91949288532855;
        } else if (building.equals("DUHM")) {
            latitude = 40.425497871850176;
            longitude = -86.92073686915023;
        } else if (building.equals("SCHM")) {
            latitude = 40.42582608685946;
            longitude = -86.91524533005077;
        } else if (building.equals("STON")) {
            latitude = 40.42463628373669;
            longitude = -86.91518791541284;
        } else if (building.equals("MTHW")) {
            latitude = 40.42465570925839;
            longitude = -86.916380863998;
        } else if (building.equals("MRRT")) {
            latitude = 40.42448573571451;
            longitude = -86.9169167339481;
        } else if (building.equals("PE") // Also cant find PE
                || building.equals("ET") // Also cant find ET
                || building.equals("IO")) { // Might not be super correct but I can't
            latitude = 39.77399193433419; // Find IO and it's outside of Lafayette
            longitude = -86.17253015792069; // So it's out of the app's scope
        } else if (building.equals("FRNY") || building.equals("Forney")) {
            latitude = 40.429587439769826;
            longitude = -86.91392277731732;
        } else return false;
        return true;
    }
}
