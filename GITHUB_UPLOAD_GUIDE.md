# Uploading Thu Chi Mộc to GitHub

1. Create a new repository at https://github.com/new (Private recommended).
2. Upload the **contents** of this project folder to the repository root, or use Git to push the folder.
3. Ensure `.github/workflows/android.yml` is included. GitHub Actions should detect it automatically.
4. Open **Actions** > **Build Thu Chi Moc APK** > **Run workflow**.
5. Download the `ThuChiMoc-debug-apk` artifact from the successful run and unzip it to get the APK.


## Git command option
Run these commands in the project folder after creating an empty GitHub repo. Replace `YOUR-USERNAME` with your account name:


```bash
git init
git add .
git commit -m "Initial Thu Chi Moc Android project"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/ThuChiMoc.git
git push -u origin main
```
