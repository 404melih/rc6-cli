public static void main(String[] args) {
    Scanner k = new Scanner(System.in);

    int[] S = s_uret();
    int[] L = l_uret(k);
    S = anahtar_olustur(S, L);

    System.out.println("Şifrelemek istediğiniz metni girin:");
    String duz_metin = k.nextLine();
    //String duz_metin = "30303030303030303030303030303030";
    String sireli = sifrele(duz_metin , S);
    System.out.println("Şifreli metin: " + sireli);

    String cozulmus = desifrele(sireli, S);
    System.out.println("Çözülmüş metin: " + cozulmus);
}




public static String sifrele (String duz_metin , int [] anahtar){
    if(duz_metin.isEmpty()) duz_metin = "00000000000000000000000000000000";
    else if(duz_metin.length() < 32){
        int eksik = 32 - duz_metin.length();
        for (int i = 0; i < eksik; i++) {
            duz_metin = "0" + duz_metin;
        }
    }
    else if(duz_metin.length() > 32){
        duz_metin = duz_metin.substring(duz_metin.length() - 32 , duz_metin.length());
    }

    int A = byte_ters_cevir((int) Long.parseLong(duz_metin.substring(0, 8), 16));
    int B = byte_ters_cevir((int) Long.parseLong(duz_metin.substring(8, 16), 16));
    int C = byte_ters_cevir((int) Long.parseLong(duz_metin.substring(16, 24), 16));
    int D = byte_ters_cevir((int) Long.parseLong(duz_metin.substring(24, 32), 16));
    int tampon;


    B = B + anahtar[0];
    D = D + anahtar[1];
    for (int i = 1; i <= 20; i++) {
        int t = sola_dondur(B * (2*B + 1) , 5);
        int u = sola_dondur(D * (2*D + 1) , 5);
        A = sola_dondur((A ^ t), u) + anahtar[2 * i];
        C = sola_dondur((C ^ u), t) + anahtar[2 * i + 1];
        tampon = A; 
        A = B; B = C; C = D; D = tampon;
    }
    A = A + anahtar[42];
    C = C + anahtar[43];


    A = byte_ters_cevir(A);
    B = byte_ters_cevir(B);
    C = byte_ters_cevir(C);
    D = byte_ters_cevir(D);


    String sonuc = sayiyi_hexe_cevir(A) + sayiyi_hexe_cevir(B) + sayiyi_hexe_cevir(C) + sayiyi_hexe_cevir(D);
    
    return sonuc;
}


public static String desifrele(String sifreli_metin, int[] anahtar) {
    int A = byte_ters_cevir((int) Long.parseLong(sifreli_metin.substring(0, 8), 16));
    int B = byte_ters_cevir((int) Long.parseLong(sifreli_metin.substring(8, 16), 16));
    int C = byte_ters_cevir((int) Long.parseLong(sifreli_metin.substring(16, 24), 16));
    int D = byte_ters_cevir((int) Long.parseLong(sifreli_metin.substring(24, 32), 16));
    int tampon;

    // Şifreleme sonundaki eklemelerin tersi
    C = C - anahtar[43];
    A = A - anahtar[42];

    // Döngü 20'den 1'e doğru geriye çalışır
    for (int i = 20; i >= 1; i--) {
        // Blok kaydırma tam tersi yönde yapılır
        tampon = D; 
        D = C; C = B; B = A; A = tampon;
        
        // t ve u formülleri şifrelemeyle aynıdır (sola_dondur)
        int t = sola_dondur(B * (2 * B + 1), 5);
        int u = sola_dondur(D * (2 * D + 1), 5);
        
        // Toplama yerine çıkarma, sola yerine sağa döndürme
        C = saga_dondur((C - anahtar[2 * i + 1]), t) ^ u;
        A = saga_dondur((A - anahtar[2 * i]), u) ^ t;
    }

    // Şifreleme başındaki eklemelerin tersi
    D = D - anahtar[1];
    B = B - anahtar[0];

    // Little-Endian'dan tekrar Hex String'e dönüşüm
    A = byte_ters_cevir(A);
    B = byte_ters_cevir(B);
    C = byte_ters_cevir(C);
    D = byte_ters_cevir(D);

    // Veya önceki yanıttaki sayiyi_hexe_cevir metodunu kullanabilirsin
    return String.format("%08X%08X%08X%08X", A, B, C, D);
}












/*public static int[] diziye_cevir(String metin){
    int boyut = metin.length();
    int sonuc = 0x00000000;
    for(int i = 0 ; i < boyut ; i++){
        char karakter = metin.charAt(i);
        sonuc = sonuc | sola_dondur((int) karakter , i * 8);
    }

}*/



public static String sayiyi_hexe_cevir(int a) {
    char[] hexKarakterler = "0123456789ABCDEF".toCharArray();
    char[] sonuc = new char[8];
    
    for (int i = 0; i < 8; i++) {
        sonuc[i] = hexKarakterler[(a >>> ((7 - i) * 4)) & 0x0F];
    }
    
    return new String(sonuc);
}
public static int byte_ters_cevir(int a) {
    int b1 = (a >>> 24) & 0xFF;
    int b2 = (a >>> 16) & 0xFF;
    int b3 = (a >>> 8) & 0xFF;
    int b4 = a & 0xFF;

    return (b4 << 24) | (b3 << 16) | (b2 << 8) | b1;
}
public static int sola_dondur(int a, int n){
    if(n == 0) return a;
    int x = a << n;
    int y = a >>> (32 - n);
    return x | y;
}
public static int saga_dondur(int a, int n){
    n = n & 31;
    if(n == 0) return a;
    int x = (a >>> n);
    int y = (a << (32 - n));
    return x | y;
}
public static int f_fonksiyonu(int A){
    int sonuc = A * (2 * A + 1);
    sonuc = sola_dondur(sonuc, 5);
    return sonuc;
}
public static int[] s_uret(){
    int P32 = 0xB7E15163;
    int Q32 = 0x9E3779B9;

    
    int[] S = new int[44];

    S[0] = P32;
    for(int i = 1; i < 44; i++){
        S[i] = S[i-1] + Q32;
    }
    return S;
}
public static int[] l_uret(Scanner k) {
    int[] L = new int[4];
    System.out.println("Lütfen anahtarı girin (128bit - 32 hexadecimal karakter) \nVarsayılan anahtar için Enter tuşuna basın");
    String anahtar = k.nextLine();
    if(anahtar.isEmpty()) anahtar = "00000000000000000000000000000000";
    else if(anahtar.length() < 32){
        int eksik = 32 - anahtar.length();
        for (int i = 0; i < eksik; i++) {
            anahtar = "0" + anahtar;
        }
    }
    else if(anahtar.length() > 32){
        anahtar = anahtar.substring(anahtar.length() - 32 , anahtar.length());
    }
    
    for(int i = 0; i < 4; i++) {
        String blok = anahtar.substring(i * 8, i * 8 + 8);
        L[i] = byte_ters_cevir((int) Long.parseLong(blok, 16));
    }
    return L;
}
public static int[] anahtar_olustur(int[] S, int[] L){
    int i = 0; int A = 0; //A -> güncel S değeri, i -> S indisi
    int j = 0; int B = 0; //B -> güncel L değeri, j -> L indisi
    
    for(int say=0 ; say < 3 * 44 ; say++){
        S[i] = sola_dondur(S[i] + A + B, 3);
        A = S[i];
        //System.out.printf("%d inci S değeri: %08X%n", say, A);
        i = (i+1) % S.length;

        L[j] = sola_dondur(L[j] + A + B, A + B);
        B = L[j];
        //System.out.printf("%d inci L değeri: %08X%n", say, B);
        j = (j+1) % L.length;
    }

    return S;
}