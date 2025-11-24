# Instrucciones rápidas para subir el proyecto a GitHub

1. Abrir terminal en:
   c:\Users\antho\OneDrive\Escritorio\PROYECTOIHC\backend\petcare-backend

2. Inicializar repo (si aplica):
   git init

3. Añadir remoto:
   git remote add origin https://github.com/AnthonySosaL/BackendJavaPetCare.git
   # Si ya existe:
   # git remote set-url origin https://github.com/AnthonySosaL/BackendJavaPetCare.git

4. Añadir y commitear:
   git add .
   git commit -m "Initial import of Spring Boot project"

5. Renombrar rama principal y subir:
   git branch -M main
   git push -u origin main

6. Si el remoto tiene commits:
   git pull --rebase origin main
   git push

7. Buenas prácticas:
   - Revisar contenido sensible antes de push (.env, keys)
   - Usar ramas para features: git checkout -b feature/nombre
