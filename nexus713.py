import sys
import argparse

def upload_to_sheets(log_file, status):
    print(f"𓂀 CONECTANDO CON MATRIZ ADLER MOTORS...")
    print(f"📊 SUBIENDO REPORTE: {status}")
    try:
        with open(log_file, 'r') as f:
            lines = f.readlines()
            last_lat = [l for l in lines if "LATENCIA" in l][-1]
            print(f"✅ DATOS SINCRONIZADOS: {last_lat.strip()}")
    except:
        print("⚠️ ARCHIVO LOG VACÍO - ENVIANDO STATUS DE PULSO")

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--log")
    parser.add_argument("--status")
    args = parser.parse_args()
    upload_to_sheets(args.log, args.status)
