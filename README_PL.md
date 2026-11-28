# Przyjemny Śnieg (Fabric 26.1.2)

## Jak działa
- Śnieg pada co jakiś czas: przerwa 30-60 min, opad maks. 8-15 min (losowo). Burze są zamieniane na spokojny śnieg.
- Pierwszy opad 3-10 min po starcie serwera.
- Deszcz we wszystkich biomach z opadami zamienia się w śnieg (bez dźwięku deszczu). Pustynie, sawanny i badlands bez opadów jak w vanilli.
- Podczas opadu wokół graczy (promień 40) układa się miękki śnieg, 1-2 warstwy. Nie ma kolizji, więc nie przeszkadza w chodzeniu, skakaniu ani mobom.
- Po ustaniu opadu śnieg topnieje sam (losowe ticki jak w vanilli, ok. 1-3 min na warstwę). Przy pochodniach, lawie i lampach (światło 10+) nie leży, a pod dachem topnieje.
- Śnieg nigdy nie niszczy trawy, kwiatów ani upraw. Układa się tylko na wolnych blokach powietrza.
- Zimne biomy (tundra itp.) działają po staremu: vanilla układa tam trwały śnieg.

## Optymalizacja
Brak block entity i własnych encji. Poza opadem mod nie robi nic oprócz jednego sprawdzenia pogody na sekundę. Podczas opadu kilka lekkich prób na gracza co 2 ticki, tylko w załadowanych chunkach.

## Ustawienia
Po pierwszym uruchomieniu powstaje plik `config/snieg.properties` (przerwy, czas opadu, liczba warstw, promień, szybkość topnienia). Zmiany po restarcie serwera.

## Testy
`/weather rain` zaczyna opad od razu (mod sam go zakończy po max. czasie). `/weather clear` kończy.

## Znane skutki uboczne
Ponieważ deszcz jest śniegiem: kociołki pod otwartym niebem napełniają się śniegiem puszystym zamiast wodą, a deszcz nie nawadnia ziemi uprawnej (woda obok działa normalnie). Wyłączysz to przez `rainBecomesSnow=false` (wtedy wizualnie znów będzie deszcz w ciepłych biomach).

## Budowanie
GitHub: wrzuć całość do repo, zakładka Actions, artifact `snieg-mod`. Jar na serwer i do każdego gracza.
