# Compare_db_type_NoSql
Projet de comparaison des vitesse d'exécution des bases de données NoSql

---

## mongodb

Dans un terminal , taper
 ```bash
 $ mongosh
 ```

- puis créer la base de donnée benchmark_db en suivat cette commande : 

```bash
test > use benchmark_db
 ```

Ouvrez ensuite le projet dans le dossier **/TestTypeDB** 
- si le projet est ouvert sur vscode et que spring-boot est installé dessus, attendre que cela charge
- si vous n'avez pas spring boot installé sur vscode, ouvrez un terminal dans le dossier /TestTypeDB et taper la commande : 

  ```bash
  $../TestTypeDB:~$ mvn install
  ```

---
## Redis
assurez vous simplement que redis-server est lancé sur votre machine par la machine : 
```bash
:~$ sudo systemctl start redis-server
```

----
<div align="center" style="color : blue">

## Lancement du projet

</div>

dans le dossier */TestTypeDB*, taper la commande : 
```bash
.../TestTypeDB:~$ mvn spring-boot:run
```
