////////////////////////////////////////////////////////////
//  CSCE 31903 Programming Paradigms
//  Fall 2025 Assignment 5 Javascript
//  Name: Ibrahim Khan
//  Date: 11/6/2025
////////////////////////////////////////////////////////////


//  You must complete the implementation of the six functions below.
//  In all cases where it is given that the arguments to a function are
//  numbers (or an array of numbers), you can assume that the correct types
//  of values are passed as arguments and don't have to check for the wrong
//  types or invalid input in the script used for testing


////////////////////////////////////////////////////////////
//  Recursion

function reverseArray(arr) {
	//  Write the body of reverseArray so that it takes an arbitrary
	//  array "arr" as an argument and returns an array with the elements
	//  of arr in the exact opposite order.  For example, if arr = [1,2,3,4]
	//  then this function must return the array [4,3,2,1].
	//  THIS FUNCTION MUST USE RECURSION OR 60% WILL BE DEDUCTED.  Also, for
	//  full credit you must not define inner functions (i.e. reverseArray must
	//  be the recursive function) and it must not use more than one parameter.


	if (arr.length <= 1) // if array has 0 or 1 element, it is already "reversed"
	{
		return arr.slice(); // return new array 
	}

	// Recusively reverse a smaller array: everything except the first element
	var smallerReversed = reverseArray(arr.slice(1)); 
	smallerReversed.push(arr[0]); // Add the original first element to end of the reversed smaller array
	return smallerReversed; // Return the new reversed array
}

function findMin(a) {
	//  Write the body of findMin so that it takes a single argument
	//  which is an array of integers (whose length can be assumed
	//  to be at least 1). findMin should return the smallest integer
	//  in the input array. 
	//  For example, findMin([8,22,4,58,481]) should return 4, and
	//  findMin([23,4438,23,5,14,3,583,24,7]) should return 3.
	//  THIS FUNCTION MUST USE RECURSION OR 60% WILL BE DEDUCTED
	//  (e.g. there must not be any loops).  Also, for full credit
	//  you must not define inner functions (i.e. findMin must be
	//  the recursive function) and it must not use more than one parameter.
	//  See http://www.w3schools.com/jsref/jsref_obj_array.asp for useful
	//  array functions in JavaScript.

	// Base case: if the array has only one element, that element is the minimum
	if (a.length === 1)
	{
		return a[0]; // returns single element
	}

	// Recursive case:
	// Find the minimum of all elements except the first
	var minOfRest = findMin(a.slice(1));

	if (a[0] < minOfRest) // Compare the first element to the minimum of the rest
	{
		return a[0]; // If the first element is smaller, it is the minimum
	}
	else
	{
		return minOfRest; // Otherwise, the minimum is in the rest of the array
	}
}

function stringFromArrays(arr1, arr2) {
	//  Write the body of stringFromArrays so that it takes two arguments
	//  which can be assumed to be two arrays of equal length containing strings
	//  and/or numbers. stringFromArrays should return a single string formed
	//  by concatenating the interleaved elements of the two arrays (treating
	//  all elements as strings). 
	//  For example, stringFromArrays(["b",221,4],[1,"foo",22]) should return
	//  "b1221foo422" and stringFromArrays([1,"a",3],[2,"b",4]) should return "12ab34".
	//  THIS FUNCTION MUST USE RECURSION OR 60% WILL BE DEDUCTED
	//  (e.g. there must not be any loops).  Also, for full credit
	//  you must not define inner functions (i.e. stringFromArrays must be
	//  the recursive function) and it must not use more than one parameter.
	//  See http://www.w3schools.com/jsref/jsref_obj_array.asp for useful
	//  array functions in JavaScript.

	// Base case: if both arrays are empty, there is nothing left to add
	if (arr1.length === 0 && arr2.length === 0)
	{
		return "";
	}

	// Take the first element of each array (as strings)
	var part = String(arr1[0]) + String(arr2[0]);
	// Recursively process the rest of both arrays and add it on the end
	return part + stringFromArrays(arr1.slice(1), arr2.slice(1));
}


////////////////////////////////////////////////////////////
//  Higher order functions

function applyToArray(a) {
	//  Write the body of applyToArray so that it takes a single
	//  argument which is an array and returns a new function.
	//  
	//  Input: The argument 'a' can be assumed to be an array
	//  (which may or may not be empty).
	//
	//  Output: applyToArray must return a function which itself takes a
	//  single argument which can be assumed to be a function (which
	//  we will call 'f' here). 'f' can be assumed to take a single
	//  argument and return a single value.  The function returned
	//  by applyToArray should return an array which is the result of
	//  applying the function f individually to each element of array a.
	//  
	//  Examples: Given the definitions of add2 and mult4 at the bottom
	//  of this page, if var f1 = applyToArray([1,2,3,4]), then f1(add2)
	//  returns [3,4,5,6], if var f2 = applyToArray([10,-20,8,0]),
	//  f2(mult4) returns [40,-80,32,0], and if var f3 = applyToArray([]),
	//  f3(add2) returns [] 

	return function(f)
	{
		var result = [];

		// Apply f to each element of 'a' and store results in 'result'
		for (var i = 0; i < a.length; i++)
		{
			result.push(f(a[i]));
		}

		return result;
	};
}

function computeMaxArr(f1, f2) 
{
	//  Write the body of computeMaxArr so that it takes two functions as arguments
	//  and returns a new function.
	//
	//  Input: Arguments f1 and f2 are assumed to be functions which each take
	//  a single integer argument and return a single integer.
	//
	//  Output: The function returned by computeMaxArr must take a single argument,
	//  an array of integers, and return an array which is the result of
	//  applying either f1 or f2 to each of the elements, where the
	//  the selection of f1 or f2 for each element is determined by which one
	//  returns the larges number.  So, for a three element array arr, the output
	//  would be the array consisting of:
	//  [max(f1(arr[0]), f2(arr[0])), max(f1(arr[1]), f2(arr[1])), max(f1(arr[2]), f2(arr[2]))]
	//  THIS FUNCTION MUST USE RECURSION OR 30% WILL BE DEDUCTED
	//  (e.g. there must not be any loops).
	//
	//  Example: Given the definitions of add2 and mult4 at the bottom of
	//  this page, if var fx = computeMaxArr(add2, mult4), then
	//  fx([-3,-2,-1,0,1,2,3]) = -1,0,1,2,4,8,12

	// Return a new function that will process an array
	return function(arr)
	{
		function build(index)
		{
			// Recursive helper that builds the result starting at position 'index'
			if (index >= arr.length)
			{
				return []; // Return an empty array
			}

			// Apply both functions to the current element
			var v1 = f1(arr[index]);
			var v2 = f2(arr[index]);

			// Pick the larger of the two
			var maxVal;
			if (v1 > v2)
			{
				maxVal = v1;
			}
			else
			{
				maxVal = v2;
			}
		

		// Recursively build the rest of the array
		var rest = build(index + 1);

		// Put current max at the front
		rest.unshift (maxVal);
		
		return rest;
		}
	
	// Start recursion at index 0
	return build(0);
	};
	
}


////////////////////////////////////////////////////////////
//  Common closure

function makeClosure() {
	//  Write the body of makeClosure so that it takes no arguments and
	//  returns an array of exactly two functions.  These two functions must be
	//  contained within the same closure.  The closure should contain two variables
	//  which are accessible to both functions.  The first should be called "counter"
	//  and should be initialized to 0.  The second should be called "arr" and should
	//  be initialized to an empty array.
	//  Assuming that the variable "funcs" was used to store the return value from
	//  makeClosure, (i.e."var funcs = makeClosure();"), then the
	//  first function in funcs, which can be referenced as funcs[0], must take exactly
	//  two numbers as arguments (arg1 and arg2).  If the value of "counter" is less
	//  than 3, it should add (arg1 + arg2) and put that sum onto the end of the array "arr".
	//  Otherwise, it should not change "arr".  Then, it should return the array "arr".
	//  The second function returned from makeClosure, funcs[1] from the above
	//  example, must take no arguments and simply increment the value of "counter" by 1
	//  and return nothing.
	
	//  Example:  If the following series of function calls were made, the correct resulting
	//  output is given.
	//
	//	var funcs = makeClosure();
	//  outStr = funcs[0](1, 2) + "<br>";			// outStr will equal "3"
	//  outStr = funcs[0](3, 4) + "<br>";			// outStr will equal "3, 7"
	//  funcs[1]();									// counter will now equal 1
	//  funcs[1]();									// counter will now equal 2
	//  outStr = funcs[0](5, 6) + "<br>";			// outStr will equal "3, 7, 11"
	//  funcs[1]();									// counter will now equal 3
	//  outStr = funcs[0](7, 8) + "<br>";			// outStr will equal "3, 7, 11"

	// Shared variables inside the closure

	var counter = 0; // Shared counter
	var arr = []; // 

	// First function: takes two numbers, maybe stores their sum
	function addIfAllowed(arg1, arg2)
	{
		if (counter < 3) // only add if counter is less than 3
		{
			arr.push(arg1 + arg2); // pus h the sum of the two arugments into the shared array
		}
		return arr; // return the current contents of the shared array
	}

	// Second function: inrements counter
	function incrementCounter()
	{
		counter = counter + 1;
		// returns nothing (undefined)
	}

	// Return both functions in an array
	return [addIfAllowed, incrementCounter];
}

////////////////////////////////////////////////////////////
//  Auxiliary functions (used for testing)

function mult4(i) {
	return i*4;
}

function add2(j) {
	return j+2;
}

function square(k) {
	return k*k;
}
