ColorADD® Official Symbol Pack Directory
==========================================

ColorSense AI separates official ColorADD® symbol assets from application logic
so that licensed symbol artwork can be integrated without modifying code.

How to install an officially licensed ColorADD® pack:
1. Obtain official symbol files and licensing permission from ColorADD.Social.
2. Copy the symbol image files (.png or .webp) into this directory:
   app/src/main/assets/coloradd_official/
   Expected filenames are listed in manifest.json (e.g., coloradd_red.png,
   coloradd_yellow.png, coloradd_blue.png, coloradd_black.png, coloradd_white.png,
   coloradd_orange.png, coloradd_green.png, coloradd_purple.png, etc.).
3. Set "licensedPackInstalled": true in manifest.json (or simply place the
   matching PNG/WEBP files; ColorAddAssetRepository automatically detects them).
4. Rebuild the app. ColorSense AI will automatically display the official symbols.
