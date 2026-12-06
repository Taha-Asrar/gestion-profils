# Gestion des profils

Application de gestion d’utilisateurs, profils et droits avec Spring Boot, Jersey, Spring GraphQL, MySQL et React/Vite.

## Démarrage

1. Démarrer MySQL et créer la base : `CREATE DATABASE gestion_profils_db;`
2. Vérifier l’URL et les identifiants MySQL dans `src/main/resources/application.properties`.
3. Dans un terminal, démarrer le backend depuis la racine :

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

4. Dans un autre terminal, lancer le frontend :

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

Ouvrir `http://localhost:5173`. Le backend écoute sur `http://localhost:8080`.

Au premier démarrage, les droits, profils et comptes de démonstration sont créés : `admin` / `1234` et `user` / `1234`. Les mots de passe sont enregistrés avec BCrypt.

## API

- Jersey REST : `/api/auth/login`, `/api/profils`, `/api/droits`
- Spring GraphQL : `POST /graphql` (interface GraphiQL : `/graphiql`)
- Le frontend conserve le JWT côté navigateur et l’envoie avec les requêtes authentifiées.
