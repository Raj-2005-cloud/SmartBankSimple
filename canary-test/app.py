from flask import Flask, render_template, request, redirect

app = Flask(__name__)

balance = 10000  # Initial balance

@app.route('/')
def home():
    return render_template('index.html')

@app.route('/dashboard')
def dashboard():
    global balance
    return render_template('dashboard.html', balance=balance)

@app.route('/deposit', methods=['POST'])
def deposit():
    global balance
    amount = float(request.form['amount'])
    balance += amount
    return redirect('/dashboard')

@app.route('/withdraw', methods=['POST'])
def withdraw():
    global balance
    amount = float(request.form['amount'])
    balance -= amount
    return redirect('/dashboard')

if __name__ == '__main__':
    app.run(debug=True)
