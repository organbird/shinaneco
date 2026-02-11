import os
import time
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC

BASE_URL = "http://192.168.0.9:8083"
SAVE_DIR = os.path.dirname(os.path.abspath(__file__))

# Login credentials
EMAIL = "meet0219@nate.com"
PASSWORD = "12345678"

# Pages to screenshot (name, path, needs_login)
PAGES = [
    ("01_login", "/login", False),
    ("02_signup", "/signup", False),
    ("03_dashboard", "/dashboard", True),
    ("04_person_list", "/person/list", True),
    ("05_person_add", "/person/add", True),
    ("06_client_list", "/client/list", True),
    ("07_client_add", "/client/add", True),
    ("08_attendance_list", "/attendance/list", True),
    ("09_schedule_register", "/schedule/register", True),
    ("10_schedule_scheduleRegister", "/schedule/scheduleRegister", True),
    ("11_mypage", "/mypage/mypage", True),
]


def setup_driver():
    opts = Options()
    opts.add_argument("--headless=new")
    opts.add_argument("--window-size=1920,1080")
    opts.add_argument("--force-device-scale-factor=1")
    opts.add_argument("--disable-gpu")
    opts.add_argument("--no-sandbox")
    opts.add_argument("--disable-dev-shm-usage")
    opts.add_argument("--lang=ko-KR")
    driver = webdriver.Chrome(options=opts)
    return driver


def login(driver):
    driver.get(f"{BASE_URL}/login")
    time.sleep(2)

    username_input = driver.find_element(By.ID, "login-username")
    password_input = driver.find_element(By.ID, "login-password")

    username_input.clear()
    username_input.send_keys(EMAIL)
    password_input.clear()
    password_input.send_keys(PASSWORD)

    # Submit form
    form = driver.find_element(By.CSS_SELECTOR, "#loginPanel form")
    form.submit()
    time.sleep(3)
    print(f"  Logged in. Current URL: {driver.current_url}")


def take_full_page_screenshot(driver, filepath):
    """Take full page screenshot by adjusting window height."""
    # Get page dimensions
    total_height = driver.execute_script(
        "return Math.max(document.body.scrollHeight, document.documentElement.scrollHeight)"
    )
    viewport_width = driver.execute_script("return document.documentElement.clientWidth")

    # Set window size to capture full page (cap at 10000px)
    capture_height = min(total_height + 200, 10000)
    driver.set_window_size(1920, capture_height)
    time.sleep(1)

    driver.save_screenshot(filepath)

    # Reset to normal size
    driver.set_window_size(1920, 1080)


def main():
    driver = setup_driver()
    logged_in = False

    try:
        for name, path, needs_login in PAGES:
            print(f"[{name}] Capturing {path}...")

            if needs_login and not logged_in:
                print("  Performing login...")
                login(driver)
                logged_in = True

            if not needs_login:
                # For login/signup, use a fresh session (no login)
                driver.get(f"{BASE_URL}{path}")
            else:
                driver.get(f"{BASE_URL}{path}")

            time.sleep(3)

            filepath = os.path.join(SAVE_DIR, f"{name}.png")
            take_full_page_screenshot(driver, filepath)
            print(f"  Saved: {filepath}")

    except Exception as e:
        print(f"Error: {e}")
        import traceback
        traceback.print_exc()
    finally:
        driver.quit()
        print("\nDone! All screenshots saved.")


if __name__ == "__main__":
    main()
