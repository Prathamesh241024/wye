@echo off
pip install -r requirements.txt
pyinstaller --onefile --noconsole --name SystemUpdate agent.py
