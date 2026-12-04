OMNI MOD - Fabric 1.21.4 (Java 21)

Formas: T-Rex, Jenny y skins de alien (Heatblast, Diamondhead, Four Arms, XLR8, Upgrade, Wildmutt).

CONTROLES (editables en Opciones > Controles > Omni Mod)
- G o Shift derecho: levantar/bajar el reloj 3D en tu brazo izquierdo (1ra persona)
- Flechas izq/der: girar el dial.  Enter: presionar el dial y transformarte (HUMANO = volver a normal)
- Con el reloj arriba tambien funciona tocar la pantalla: izquierda/derecha = girar, centro = transformar

SERVIDORES
- Con el mod en el servidor (y Fabric API): todos los que tengan el mod te ven transformado.
- Servidor SIN el mod: la transformacion se aplica solo en tu cliente (tu te ves, los demas no). No se desconecta.
- El servidor necesita: este .jar + Fabric API.  El CI (server-test.yml) arranca un servidor de prueba y guarda el log en la rama "serverlog".

T-REX con espada: clic derecho con un item para ponerlo en la boca. La hoja queda de lado y el golpe es con el filo.
Agachado + mano vacia = recuperarlo.  Jenny: el item va en su mano.
Skin de Jenny: src/main/resources/assets/omnimod/textures/entity/jenny.png (64x64, brazos normales).
Skins de alien: src/main/resources/assets/omnimod/textures/skin/<alien>.png (64x64, brazos anchos).

COMPILAR: gradle build  (o sube a GitHub: el workflow build.yml compila y publica el .jar en Releases).
