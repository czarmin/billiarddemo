3d Grafikus Rendszerek HF2 -- Billiárd játék demo
Run: gradlew jsRun

Implementált funkciók:

- Avatar: Balklikk lenyomásával lehet az ütés erejét meghatározni. Ha meglöki a golyót
- Közeg: A játékos és a lövedék veszít a lendületéből
- Lövedék: SPACe gomb lenyomásával másodpercenként egy lövedéket kilőhetünk
- Tollas: A lövedék és az avatar abba az irányba néz amerre mozog
- Ütközés: Minden mozgó entitás tud ütközni egymással és a pályával
- Pattanó: Amik összeütköznek azok elpattannak.
- Propeller: A játékos körül kering a dákó, ami elüti a játékost.
- Kamera: A játékost követi a kamera.

Használat:
Balklikk: játékos kilövése
SPACE: lövés

Kicsit jobban kidolgoztam és csináltam tilemappinget is, mert lehet majd kifejteném egy rendes játékba szabadidőmben. A tilemappinget a GPU-ra írtam, kiváncsi voltam, hogy hogyan lehetne megoldani. A GPU csak egy tilemap atlast kap és egy floatarrayt, ami maga a pálya.