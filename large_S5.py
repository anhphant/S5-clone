#!/usr/bin/python
from asyncio import tasks
import os
import threading
import subprocess
import os
from concurrent.futures import ThreadPoolExecutor, as_completed
import time
import re
import random
import argparse

ins_name  = ['a280']
# Item Factor in [1, 10]
IFs = [1]
# KPtypes
Types = ['bounded-strongly-corr']

# Knapsack categorie [1, 10]
Caps = [1]
random.seed(42)
init_seed = random.randint(1, 1000000)
print(f"Initial random seed: {init_seed}")
# nb of iterations
number_of_runs = 1
start_run = 0

def parse_arguments():
	parser = argparse.ArgumentParser(description='Run multithreaded tasks')
	parser.add_argument(
		'--workers',
		type=int,
		default=4,
		help='Number of worker threads (default: 3)'
	)
	parser.add_argument(
		'--number_of_runs',
		type=int,
		default=1,
		help='Number of runs (default: 6)'
	)

	parser.add_argument(
		'--start_run',
		type=int,
		default=0,
		help='Start run (default: 0)'
	)

	return parser.parse_args()

def run_java_command_all_runs(ins, f, type_val, cap, rep):
	"""Execute all runs for a given instance configuration with sleep between runs"""
	c = str(cap)
	if cap < 10:
		c = '0' + c

	# print(re.findall('(\d+)', ins))
	n = int(re.findall('\d+', ins)[-1])

	instance = f'{ins}_n{(n - 1)*f}_{type_val}_{c}.ttp'

	JAR_PATH = os.path.join(os.path.dirname(__file__), "S5.jar")
	command = f'java -Xmx10g -jar "{JAR_PATH}" {instance} large_S5.csv 30000'

	print(f"Starting: {instance} (Run {rep + 1}/{number_of_runs})")

	try:
		start_time = time.time()

		result = subprocess.run(command, shell=True, capture_output=True, text=True)

		elapsed = time.time() - start_time

		with open("large_S5.csv", "a", encoding="utf-8") as f:
			f.write(f"{instance},Run{rep+1},Runtime,{elapsed:.2f}\n")
		print(f"Completed: {instance} Run {rep + 1} (Return code: {result.returncode})")

		if result.stderr:
			print(f"Error in {instance} Run {rep + 1}: {result.stderr}")

	except Exception as e:
		print(f"Exception in {instance} Run {rep + 1}: {e}")

	# Sleep between runs (but not after the last run)
	if rep < number_of_runs - 1:
		time.sleep(10)


def list_tasks():
	tasks = []
	for ins in ins_name:
		for f in IFs:
			for type_val in Types:
				for cap in Caps:
					tasks.append((ins, f, type_val, cap))
	return tasks


# Method 2: ThreadPoolExecutor (Recommended approach)
def run_multithreaded(max_workers=4):
	"""Run Java commands using ThreadPoolExecutor"""

	# Prepare all instance configurations

	ts = list_tasks()
	tasks = []

	for rep in range(start_run, number_of_runs):
		for tsk in ts:
			tasks.append((*tsk, rep))


	# tasks = tasks[0:1]
	print(f"Starting {len(tasks)} instance configurations with {max_workers} threads...")
	print(f"Each configuration will run {number_of_runs} times with 10-second delays")
	print(f"Estimate time to finish all configuration is {len(tasks)*10/(max_workers*60)} hours")
	# Execute with thread pool
	with ThreadPoolExecutor(max_workers=max_workers) as executor:
		# Submit all tasks
		future_to_task = {
			executor.submit(run_java_command_all_runs, ins, f, type_val, cap, rep): (ins, f, type_val, cap, rep)
			for ins, f, type_val, cap, rep in tasks
		}

		# Process completed tasks
		completed = 0
		for future in as_completed(future_to_task):
			completed += 1
			task = future_to_task[future]
			try:
				future.result()  # Get result (or raise exception if occurred)
				print(f"✓ Progress: {completed}/{len(tasks)} instance configurations completed")
			except Exception as e:
				print(f"✗ Task {task} generated an exception: {e}")

	print("All tasks completed!")

if __name__ == "__main__":
	# Run with 4 threads (adjust based on your system capabilities)

	args = parse_arguments()

	assert  (args.start_run < args.number_of_runs)

	start_run = args.start_run
	number_of_runs = args.number_of_runs
	run_multithreaded()









